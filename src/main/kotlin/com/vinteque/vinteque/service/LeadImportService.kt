
package com.vinteque.vinteque.service

import com.vinteque.vinteque.model.Lead
import com.vinteque.vinteque.model.LeadFunnelType
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.springframework.dao.DataAccessException
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.io.ByteArrayOutputStream
import java.util.Base64

data class LeadImportResult(
    val success: Boolean,
    val message: String,
    val insertedCount: Int,
    val failedCount: Int,
    val failedFile: String? = null
)

@Service
class LeadImportService(
    private val rowImportService: LeadRowImportService
) {

    companion object {
        private const val NAME = 0
        private const val EMAIL = 1
        private const val PHONE = 2
        private const val COMPANY = 3
        private const val ROLE = 4
        private const val SOURCE = 5
        private const val FUNNEL = 6
        private const val CURRENT_STAGE = 7

        private val EXPECTED_HEADERS = listOf(
            "name",
            "email",
            "phone",
            "company",
            "role",
            "source",
            "funnel",
            "current_stage"
        )
    }

    fun importExcel(file: MultipartFile): LeadImportResult {

        require(!file.isEmpty) {
            "Please upload a non-empty Excel file"
        }

        require(
            file.originalFilename
                ?.endsWith(".xlsx", ignoreCase = true) == true
        ) {
            "Only .xlsx files are supported"
        }

        file.inputStream.use { input ->
            WorkbookFactory.create(input).use { workbook ->

                require(workbook.numberOfSheets > 0) {
                    "The Excel file contains no worksheets"
                }

                val sheet = workbook.getSheetAt(0)

                val header = sheet.getRow(0)
                    ?: throw IllegalArgumentException(
                        "The Excel file has no header row"
                    )

                val formatter = DataFormatter()

                // Validate all eight required headers in order.
                val actualHeaders = EXPECTED_HEADERS.indices.map { column ->
                    formatter.formatCellValue(
                        header.getCell(column)
                    ).trim().lowercase()
                }

                require(actualHeaders == EXPECTED_HEADERS) {
                    "Headers must be ${EXPECTED_HEADERS.joinToString(", ")} in that order"
                }

                val failedWorkbook = XSSFWorkbook()
                val failedSheet =
                    failedWorkbook.createSheet("Failed Rows")

                // Copy the eight original headers.
                val failedHeader = failedSheet.createRow(0)

                EXPECTED_HEADERS.indices.forEach { column ->
                    failedHeader.createCell(column).setCellValue(
                        formatter.formatCellValue(
                            header.getCell(column)
                        )
                    )
                }

                // Error is the ninth column, index 8.
                failedHeader.createCell(EXPECTED_HEADERS.size)
                    .setCellValue("error")

                var insertedCount = 0
                var failedCount = 0

                for (rowIndex in 1..sheet.lastRowNum) {
                    val row = sheet.getRow(rowIndex) ?: continue

                    // Read exactly eight columns.
                    val values = EXPECTED_HEADERS.indices.map { column ->
                        formatter.formatCellValue(
                            row.getCell(column)
                        ).trim()
                    }

                    // Ignore completely blank rows.
                    if (values.all { it.isBlank() }) {
                        continue
                    }

                    val error = try {
                        val name = values[NAME]
                        val email = values[EMAIL]
                        val phone = values[PHONE]
                        val company = values[COMPANY]
                        val role = values[ROLE]
                        val source = values[SOURCE]
                        val funnelText = values[FUNNEL]
                        val currentStage = values[CURRENT_STAGE]

                        require(name.isNotBlank()) {
                            "Name is required"
                        }

                        require(email.isNotBlank()) {
                            "Email is required"
                        }

                        require(
                            email.matches(
                                Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                            )
                        ) {
                            "Invalid email address"
                        }

                        require(currentStage.isNotBlank()) {
                            "Current stage is required"
                        }

                        // Convert the Excel text to the Kotlin enum.
                        val funnel = parseFunnel(funnelText)

                        val lead = Lead(
                            name = name,
                            email = email,
                            phone = phone.takeIf { it.isNotBlank() },
                            company = company.takeIf { it.isNotBlank() },
                            role = role.takeIf { it.isNotBlank() },
                            source = source.takeIf { it.isNotBlank() },
                            funnel = funnel,
                            currentStage = currentStage
                        )

                        // Each row should have its own transaction.
                        rowImportService.insert(lead)

                        null
                    } catch (ex: IllegalArgumentException) {
                        ex.message ?: "Invalid row data"
                    } catch (ex: DataAccessException) {
                        "Database rejected this row. Check required fields, duplicates, and current stage."
                    } catch (ex: Exception) {
                        "Import failed. Please check this row and try again."
                    }

                    if (error == null) {
                        insertedCount++
                    } else {
                        val failedRow =
                            failedSheet.createRow(failedCount + 1)

                        // Preserve all eight original values.
                        values.forEachIndexed { column, value ->
                            failedRow.createCell(column)
                                .setCellValue(value)
                        }

                        // Write the error in column 8, not column 3.
                        failedRow.createCell(EXPECTED_HEADERS.size)
                            .setCellValue(error)

                        failedCount++
                    }
                }

                val failedFileBase64 = if (failedCount > 0) {
                    ByteArrayOutputStream().use { output ->
                        failedWorkbook.use { resultWorkbook ->
                            resultWorkbook.write(output)
                        }
                        val failedWorkbookBytes = output.toByteArray()
                        Base64.getEncoder().encodeToString(failedWorkbookBytes)
                    }
                } else {
                    failedWorkbook.close()
                    null
                }


                return LeadImportResult(
                    success = failedCount == 0,
                    message = if (failedCount == 0) {
                        "All rows imported successfully"
                    } else {
                        "Import completed with some failed rows"
                    },
                    insertedCount = insertedCount,
                    failedCount = failedCount,
                    failedFile = failedFileBase64
                )
            }
        }
    }

    private fun parseFunnel(value: String): LeadFunnelType {
        if (value.isBlank()) {
            return LeadFunnelType.OUTBOUND
        }

        return LeadFunnelType.entries.firstOrNull {
            it.name.equals(value.trim(), ignoreCase = true)
        } ?: throw IllegalArgumentException(
            "Invalid funnel '$value'. Allowed values: INBOUND, OUTBOUND"
        )
    }
}
