package com.vinteque.vinteque.config.security

import com.vinteque.vinteque.repository.UserRepository
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.stereotype.Component
import org.springframework.util.AntPathMatcher
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtFilter(
    private val jwtUtil: JwtUtil,
    private val userRepository: UserRepository
): OncePerRequestFilter() {

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        val excludedPaths = listOf<String>(
            "/public/**",
            "/uploads/**"
        )
        val pathMatcher= AntPathMatcher()
        val path = request.servletPath
        println(path)
        println(excludedPaths.any { pathMatcher.match(it, path) })
        return excludedPaths.any { pathMatcher.match(it, path) }
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        println("in dofilter now")
        val token = request.cookies.find { it.name == "token" }?.value
        if (token == null) {
            filterChain.doFilter(request, response)
            return
        }

        val email = jwtUtil.getClaimsFromToken(token).subject
        val user = userRepository.findByIdOrNull(email)
        val auth = user?.let { UsernamePasswordAuthenticationToken(it,null,emptyList<GrantedAuthority>()) }
        SecurityContextHolder.getContext().authentication = auth
        filterChain.doFilter(request, response)
    }

}