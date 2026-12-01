package com.vinteque.vinteque.controller

import com.vinteque.vinteque.config.security.JwtUtil
import com.vinteque.vinteque.dto.PasswordUpdateDto
import com.vinteque.vinteque.repository.UserRepository
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/user")
class UserController(
    private val jwtUtil: JwtUtil,
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {

    @GetMapping("/verify")
    fun verifyToken(): ResponseEntity.BodyBuilder {
        // to be handled by the global security
        return ResponseEntity.ok()
    }

    @PostMapping("/logout")
    fun logout(response: HttpServletResponse): ResponseEntity.BodyBuilder {
        val cookie= Cookie("token","")
        cookie.isHttpOnly=true
        cookie.maxAge=0
        cookie.path="/"
        response.addCookie(cookie)
        return ResponseEntity.ok()
    }

    @PatchMapping("/update-password")
    fun updatePassword(
        @RequestBody passwordUpdateDto: PasswordUpdateDto,
        request: HttpServletRequest,
    ): ResponseEntity.BodyBuilder {
        val token= request.cookies.find { it.name == "token" }?.value
        val claims= jwtUtil.getClaimsFromToken(token!!)
        val user=userRepository.findByEmail(claims.subject)
        if (passwordEncoder.matches(passwordUpdateDto.currentPassword,user!!.password)){
            user.password = passwordEncoder.encode(passwordUpdateDto.currentPassword).toString()
            userRepository.save(user)
        }
        return ResponseEntity.ok()
    }
}