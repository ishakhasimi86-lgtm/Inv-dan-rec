package com.example.util

import java.security.SecureRandom
import kotlin.math.ln

data class PasswordStrength(
    val score: Int, // 1 to 4
    val label: String,
    val colorHex: Long,
    val feedback: String
)

object PasswordGenerator {

    private val random = SecureRandom()

    private const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#\$%^&*()-_=+[]{}|;:,.<>?"
    private const val AMBIGUOUS = "il1Lo0O"

    fun generate(
        length: Int = 16,
        includeUpper: Boolean = true,
        includeLower: Boolean = true,
        includeDigits: Boolean = true,
        includeSymbols: Boolean = true,
        excludeAmbiguous: Boolean = false
    ): String {
        var charPool = ""
        val guaranteedChars = mutableListOf<Char>()

        if (includeUpper) {
            val upper = if (excludeAmbiguous) UPPERCASE.filter { it !in AMBIGUOUS } else UPPERCASE
            if (upper.isNotEmpty()) {
                charPool += upper
                guaranteedChars.add(upper[random.nextInt(upper.length)])
            }
        }
        if (includeLower) {
            val lower = if (excludeAmbiguous) LOWERCASE.filter { it !in AMBIGUOUS } else LOWERCASE
            if (lower.isNotEmpty()) {
                charPool += lower
                guaranteedChars.add(lower[random.nextInt(lower.length)])
            }
        }
        if (includeDigits) {
            val digits = if (excludeAmbiguous) DIGITS.filter { it !in AMBIGUOUS } else DIGITS
            if (digits.isNotEmpty()) {
                charPool += digits
                guaranteedChars.add(digits[random.nextInt(digits.length)])
            }
        }
        if (includeSymbols) {
            charPool += SYMBOLS
            guaranteedChars.add(SYMBOLS[random.nextInt(SYMBOLS.length)])
        }

        if (charPool.isEmpty()) {
            charPool = LOWERCASE + DIGITS
        }

        val resultChars = mutableListOf<Char>()
        resultChars.addAll(guaranteedChars)

        while (resultChars.size < length) {
            resultChars.add(charPool[random.nextInt(charPool.length)])
        }

        // Shuffle securely
        resultChars.shuffle(random)
        return resultChars.take(length).joinToString("")
    }

    fun evaluateStrength(password: String): PasswordStrength {
        if (password.length < 6) {
            return PasswordStrength(1, "Sangat Lemah", 0xFFE53935, "Terlalu pendek, minimum 8 aksara disyorkan.")
        }

        var poolSize = 0
        if (password.any { it.isUpperCase() }) poolSize += 26
        if (password.any { it.isLowerCase() }) poolSize += 26
        if (password.any { it.isDigit() }) poolSize += 10
        if (password.any { !it.isLetterOrDigit() }) poolSize += 32

        // Entropy in bits = length * log2(poolSize)
        val entropy = if (poolSize > 0) password.length * (ln(poolSize.toDouble()) / ln(2.0)) else 0.0

        return when {
            entropy < 36 -> PasswordStrength(1, "Lemah", 0xFFE53935, "Mudah diteka. Tambahkan nombor & simbol.")
            entropy < 60 -> PasswordStrength(2, "Sederhana", 0xFFFB8C00, "Cukup baik, tetapi disyorkan 12+ aksara.")
            entropy < 80 -> PasswordStrength(3, "Kuat", 0xFF43A047, "Kata laluan selamat untuk akaun umum.")
            else -> PasswordStrength(4, "Sangat Kuat", 0xFF00897B, "Perlindungan tinggi bertaraf industri.")
        }
    }
}
