package com.lucyfer.spring_lerning_1.controllers

import com.lucyfer.spring_lerning_1.database.repository.UserRepository
import com.lucyfer.spring_lerning_1.security.AuthServices
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Pattern
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController


//val passwordRegex = Regex(
//    "^(?=.*[0-9])" +         // At least 1 digit
//            "(?=.*[a-z])" +          // At least 1 lowercase letter
//            "(?=.*[A-Z])" +          // At least 1 uppercase letter
//            "(?=.*[@#$%^&+=])" +     // At least 1 special character
//            "(?=\\S+$)" +            // No whitespace allowed
//            ".{8,}" +                // At least 8 characters long
//            "$"                      // End of string
//)

@RestController
@RequestMapping("/auth")
class AuthController(private val authServices: AuthServices) {
    
    data class AuthRequest(
        @field:Email(message = "Invalid email format")
        val email: String,
        @field:Pattern(regexp = "^(?=.*[0-9])" + "(?=.*[a-z])" + "(?=.*[A-Z])" + "(?=.*[@#$%^&+=])" + "(?=\\S+$)" + ".{8,}" + "$"    , message = "Password must be 8 character long")
        val password: String
    )
    
    data class RefreshRequest(
        val refreshToken: String
    )
    
    @PostMapping("/register")
    fun register(
        @Valid @RequestBody body: AuthRequest
    ){
        authServices.registerUser(
            email = body.email,
            password = body.password
        )
    }   
    @PostMapping("/login")
    fun login(
        @RequestBody body: AuthRequest
    ): AuthServices.TokenPair{
        return  authServices.loginUser(
            email = body.email,
            password = body.password
        )
    }
    
    @PostMapping("/refresh")
    fun refresh(
        @RequestBody body: RefreshRequest
    ): AuthServices.TokenPair{
        return  authServices.refresh(
            refreshToken = body.refreshToken
        )
    }
    
}