package com.vinteque.vinteque.repository

import com.vinteque.vinteque.model.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository: JpaRepository<User, String> {
    fun findByEmail(email:String): User?
}