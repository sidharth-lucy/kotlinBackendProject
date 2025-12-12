package com.lucyfer.spring_lerning_1.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter


@Component
class JwtAuthFilter(private val jwtServices: JWTServices): OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authHeader= request.getHeader("Authorization")
        if(authHeader!=null && authHeader.startsWith("Bearer ")){
            if(jwtServices.validateAccessToken(authHeader)){
                val userId = jwtServices.getUserIdFromToken(authHeader)

                val auth = UsernamePasswordAuthenticationToken(userId,null,emptyList())
                SecurityContextHolder.getContext().authentication = auth
            }
        }
        filterChain.doFilter(request,response)
    }

}