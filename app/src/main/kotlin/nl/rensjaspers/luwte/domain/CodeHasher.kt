package nl.rensjaspers.luwte.domain

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class HashedCode(val salt: String, val hash: String)

class CodeHasher {
    fun createHash(code: String): HashedCode {
        val salt = ByteArray(SALT_BYTES).also(SecureRandom()::nextBytes).toHexString()
        return HashedCode(salt, calculateHash(code, salt))
    }

    fun matches(code: String, saved: HashedCode): Boolean {
        return MessageDigest.isEqual(calculateHash(code, saved.salt).toByteArray(), saved.hash.toByteArray())
    }

    private fun calculateHash(code: String, salt: String): String {
        val spec = PBEKeySpec(code.toCharArray(), salt.hexToByteArray(), ROUNDS, HASH_BITS)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded.toHexString()
    }

    private companion object {
        const val SALT_BYTES = 16
        const val ROUNDS = 10_000
        const val HASH_BITS = 256
    }
}
