package com.lucyfer.spring_lerning_1.security

import com.lucyfer.spring_lerning_1.database.model.RefreshToken
import com.lucyfer.spring_lerning_1.database.model.User
import com.lucyfer.spring_lerning_1.database.repository.RefreshTokenRepository
import com.lucyfer.spring_lerning_1.database.repository.UserRepository
import org.apache.coyote.BadRequestException
import org.bson.types.ObjectId
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64

@Service
class AuthServices(
    private val jwtServices: JWTServices,
    private val userRepository: UserRepository,
    private val hashEncoder: HashEncoder,
    private val refreshTokenRepository: RefreshTokenRepository
) {

    data class TokenPair(
        val accessToken: String,
        val refreshToken: String
    )

    fun registerUser(email: String,password: String): User {
        val user = userRepository.findByEmail(email.trim())
        if(user!=null){
            throw ResponseStatusException(HttpStatus.CONFLICT,"User already exist")
        }
        return userRepository.save<User>(
            User(email= email, hashedPassword = hashEncoder.encode(password))
        )
    }

    fun loginUser(email: String,password: String): TokenPair{
        val user = userRepository.findByEmail(email) ?: throw BadCredentialsException("Invalid Credential")
        if(!hashEncoder.matches(password,user.hashedPassword)){
            throw BadCredentialsException("Invalid Credential")
        }
        val newAccessToken = jwtServices.generateAccessToken(user.id.toHexString())
        val newRefreshToken = jwtServices.generateRefreshToken(user.id.toHexString())
        storeRefreshToken(
            userId = user.id,
            rawRefreshToken = newRefreshToken
        )
        return TokenPair(newAccessToken,newRefreshToken)
    }

    @Transactional
    fun refresh(refreshToken: String): TokenPair{
        if(!jwtServices.validateRefreshToken(refreshToken)){
            throw ResponseStatusException(HttpStatusCode.valueOf(401),"Invalid refresh token")
        }
        val userId = jwtServices.getUserIdFromToken(refreshToken)
        val user = userRepository.findById(ObjectId(userId)).orElseThrow{
            throw ResponseStatusException(HttpStatusCode.valueOf(401),"Invalid refresh token")
        }

        val hashed = hashToken(refreshToken)
        refreshTokenRepository.findByUserIdAndHashedToken(
            userId = ObjectId(userId),
            hashedToken = hashed
        ) ?: throw ResponseStatusException(HttpStatusCode.valueOf(401),"refreshed token not valid ")

        refreshTokenRepository.deleteByUserIdAndHashedToken(userId = ObjectId(userId),
            hashedToken = hashed)

        val newAccessToken = jwtServices.generateAccessToken(userId)
        val newRefreshToken = jwtServices.generateRefreshToken(userId)
        storeRefreshToken(
            userId = user.id,
            rawRefreshToken = newRefreshToken
        )
        return TokenPair(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken
        )
    }


    private fun storeRefreshToken(userId: ObjectId, rawRefreshToken: String){
        val hashed = hashToken(rawRefreshToken)
        val expiryMs = jwtServices.refreshTokenValidatyMs
        val expireAt = Instant.now().plusMillis(expiryMs)

        refreshTokenRepository.save(RefreshToken(
            userId = userId,
            expireAt = expireAt,
            hashedToken = hashed,
        ))

    }

    private fun hashToken(token: String): String{
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(token.encodeToByteArray())
        return Base64.getEncoder().encodeToString(hashBytes)
    }


}