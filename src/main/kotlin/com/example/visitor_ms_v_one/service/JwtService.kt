package com.example.visitor_ms_v_one.service

import io.jsonwebtoken.*
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.*
import javax.crypto.SecretKey

@Service
class JwtService {

    companion object {
        private const val MIN_SECRET_LENGTH = 32
    }

    @Value("\${app.jwt.secret}")
    private lateinit var jwtSecret: String

    @Value("\${app.jwt.expiration:86400000}")
    private val jwtExpiration: Long = 86400000

    private fun getSigningKey(): SecretKey {
        if (jwtSecret.length < MIN_SECRET_LENGTH) {
            throw IllegalStateException("JWT secret too short")
        }
        return Keys.hmacShaKeyFor(jwtSecret.toByteArray(Charsets.UTF_8))
    }

    fun generateToken(
        userId: Long,
        email: String,
        roleId: Long,
        username: String
    ): String {

        // THIS WAS THE BUG: mapOf() is immutable → cannot add "roles"
        // Fix: use mutableMapOf()
        val claims = mutableMapOf<String, Any>(
            "userId" to userId,
            "email" to email,
            "roleId" to roleId,
            "username" to username
        )

        // ADD THE ROLES CLAIM — THIS WAS MISSING!
        claims["roles"] = when (roleId) {
            1L -> listOf("ROLE_ADMIN")
            2L -> listOf("ROLE_RECEPTIONIST")
            3L -> listOf("ROLE_HOST")
            4L -> listOf("ROLE_SECURITY")
            else -> emptyList()
        }

        return Jwts.builder()
            .setIssuer("visitor-ms")
            .setSubject(username)
            .setId(UUID.randomUUID().toString())
            .setIssuedAt(Date())
            .setExpiration(Date(System.currentTimeMillis() + jwtExpiration))
            .addClaims(claims)
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact()
    }

    fun validateToken(token: String, username: String? = null): Boolean {
        return try {
            val claims = extractAllClaims(token)
            if (isTokenExpired(token)) return false
            if (username != null && !claims.subject.equals(username, ignoreCase = true)) return false
            true
        } catch (e: Exception) {
            false
        }
    }

    fun extractUsername(token: String): String = extractAllClaims(token).subject
    fun extractEmail(token: String): String = extractAllClaims(token).get("email", String::class.java) ?: ""
    fun extractUserId(token: String): Long = extractAllClaims(token).get("userId", Long::class.javaObjectType) ?: 0L
    fun extractRoleId(token: String): Long = extractAllClaims(token).get("roleId", Long::class.javaObjectType) ?: 0L

    fun extractRoles(token: String): List<String> {
        return try {
            val roleId = extractRoleId(token)
            when (roleId) {
                1L -> listOf("ROLE_ADMIN")
                2L -> listOf("ROLE_RECEPTIONIST")
                3L -> listOf("ROLE_HOST")
                4L -> listOf("ROLE_SECURITY")
                else -> emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun extractIssuedAt(token: String): Date = extractAllClaims(token).issuedAt
    fun extractExpiration(token: String): Date = extractAllClaims(token).expiration
    fun extractTokenId(token: String): String = extractAllClaims(token).id ?: ""
    fun extractIssuer(token: String): String = extractAllClaims(token).issuer ?: ""

    fun extractAllUserInfo(token: String): Map<String, Any> {
        val claims = extractAllClaims(token)
        return mapOf(
            "username" to (claims.subject ?: ""),
            "userId" to (claims.get("userId") ?: 0L),
            "email" to (claims.get("email") ?: ""),
            "roleId" to (claims.get("roleId") ?: 0L),
            "roles" to extractRoles(token),
            "issuedAt" to claims.issuedAt,
            "expiresAt" to claims.expiration,
            "tokenId" to (claims.id ?: ""),
            "issuer" to (claims.issuer ?: "")
        )
    }

    fun getTimeUntilExpiration(token: String): Long {
        return extractExpiration(token).time - System.currentTimeMillis()
    }

    fun isTokenAboutToExpire(token: String, thresholdMillis: Long = 300000): Boolean {
        return getTimeUntilExpiration(token) <= thresholdMillis
    }

    private fun extractAllClaims(token: String): Claims =
        Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .body

    private fun isTokenExpired(token: String): Boolean =
        extractExpiration(token).before(Date())

//    fun validateTokenStructure(token: String): Boolean {
//        return try {
//            token.count { it == '.' } == 2 &&
//                    Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token)
//            true
//        } catch (e: Exception) {
//            false
//        }
//    }
}