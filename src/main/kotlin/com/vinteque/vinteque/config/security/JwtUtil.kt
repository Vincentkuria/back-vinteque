package com.vinteque.vinteque.config.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component
import java.util.Date
import javax.crypto.SecretKey

@Component
class JwtUtil(
    private val env: Environment
) {
    val jwtSecret=env.getProperty("jwt.secret")
    val key: SecretKey =Keys.hmacShaKeyFor(jwtSecret!!.toByteArray())

    fun generateToken(email:String): String {
        return Jwts.builder()
            .subject(email)
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + 60000 * 60*24))
            .signWith(key, Jwts.SIG.HS512)
            .compact()
    }

    fun getClaimsFromToken(token: String): Claims {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
    }
}