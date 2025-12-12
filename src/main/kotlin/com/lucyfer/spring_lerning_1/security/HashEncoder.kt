package com.lucyfer.spring_lerning_1.security

import org.springframework.security.crypto.bcrypt.BCrypt
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component


@Component
class HashEncoder {
    private val bcrypt= BCryptPasswordEncoder()

    fun encode(raw: String): String{
        return bcrypt.encode(raw)
    }

    fun matches(raw: String,hashed: String): Boolean{
        return bcrypt.matches(raw,hashed)
    }




}