package com.lucyfer.spring_lerning_1.database.model

import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document


@Document("users_db")
data class User(
    @Id val id: ObjectId= ObjectId(),
    val email: String,
    val hashedPassword: String
)
