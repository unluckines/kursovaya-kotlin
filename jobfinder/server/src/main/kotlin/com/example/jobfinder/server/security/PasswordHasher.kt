package com.example.jobfinder.server.security

import at.favre.lib.crypto.bcrypt.BCrypt

// хеширование паролей bcrypt
object PasswordHasher {

    private const val COST = 10

    fun hash(password: String): String =
        BCrypt.withDefaults().hashToString(COST, password.toCharArray())

    fun verify(password: String, hash: String): Boolean =
        BCrypt.verifyer().verify(password.toCharArray(), hash).verified
}
