package com.lucyfer.spring_lerning_1.database.repository

import com.lucyfer.spring_lerning_1.database.model.User
import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository

interface UserRepository: MongoRepository<User, ObjectId> {

    fun findByEmail(email: String): User?

}