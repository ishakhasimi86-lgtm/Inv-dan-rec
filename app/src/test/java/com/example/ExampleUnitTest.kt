package com.example

import com.example.util.PasswordGenerator
import com.example.util.QrCodeGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testPasswordGenerationLength() {
        val pwd = PasswordGenerator.generate(length = 20)
        assertEquals(20, pwd.length)
    }

    @Test
    fun testPasswordStrength() {
        val strongPwd = PasswordGenerator.generate(length = 18, includeUpper = true, includeDigits = true, includeSymbols = true)
        val strength = PasswordGenerator.evaluateStrength(strongPwd)
        assertTrue(strength.score >= 3)
    }

    @Test
    fun testQrMatrixGeneration() {
        val matrix = QrCodeGenerator.encodeToMatrix("INV-2026-001")
        assertNotNull(matrix)
        assertTrue(matrix.isNotEmpty())
        assertTrue(matrix.size >= 21) // QR code min size
    }
}
