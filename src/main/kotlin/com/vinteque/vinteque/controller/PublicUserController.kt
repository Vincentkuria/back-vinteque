package com.vinteque.vinteque.controller

import com.vinteque.vinteque.config.security.JwtUtil
import com.vinteque.vinteque.repository.UserRepository
import jakarta.servlet.http.Cookie
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/public/user")
class PublicUserController(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil
) {

    @PostMapping("/login")
    fun login(@RequestParam email: String, @RequestParam password: String, response: HttpServletResponse): ResponseEntity.BodyBuilder {
        println(
            "IN the login bro"
        )
        val user = userRepository.findByEmail(email)
        println(passwordEncoder.matches(password,user?.password))
        if(passwordEncoder.matches(password,user?.password)){
            val token= jwtUtil.generateToken(user!!.email)
            println(token)
            val cookie= Cookie("token", token)
            cookie.path = "/"
            cookie.isHttpOnly = true
            cookie.maxAge = 3600*4
            response.addCookie(cookie)
            return ResponseEntity.ok()
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
    }



}