package ua.education.eventplatform.domain.validation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PasswordValidatorTest {

    @Test
    fun registrationRejectsBlankPassword() {
        assertEquals(PasswordValidationError.REQUIRED, PasswordValidator.validateForRegistration(""))
        assertEquals(PasswordValidationError.REQUIRED, PasswordValidator.validateForRegistration("        "))
    }

    @Test
    fun registrationRejectsPasswordShorterThan8Chars() {
        assertEquals(PasswordValidationError.TOO_SHORT, PasswordValidator.validateForRegistration("Abc1234"))
    }

    @Test
    fun registrationRequiresAsciiUppercaseLetter() {
        assertEquals(PasswordValidationError.MISSING_UPPERCASE, PasswordValidator.validateForRegistration("abcdefg1"))
        assertEquals(PasswordValidationError.MISSING_UPPERCASE, PasswordValidator.validateForRegistration("Аbcdefg1"))
    }

    @Test
    fun registrationRequiresAsciiLowercaseLetter() {
        assertEquals(PasswordValidationError.MISSING_LOWERCASE, PasswordValidator.validateForRegistration("ABCDEFG1"))
        assertEquals(PasswordValidationError.MISSING_LOWERCASE, PasswordValidator.validateForRegistration("Aбвгде12"))
    }

    @Test
    fun registrationRequiresAsciiDigit() {
        assertEquals(PasswordValidationError.MISSING_DIGIT, PasswordValidator.validateForRegistration("Abcdefgh"))
    }

    @Test
    fun registrationAcceptsValidPasswordWithOrWithoutSpecialChars() {
        assertNull(PasswordValidator.validateForRegistration("Abcdefg1"))
        assertNull(PasswordValidator.validateForRegistration("User123!"))
        assertNull(PasswordValidator.validateForRegistration("Admin123!"))
    }

    @Test
    fun loginOnlyRequiresNonBlankPassword() {
        assertEquals(PasswordValidationError.REQUIRED, PasswordValidator.validateForLogin(""))
        assertEquals(PasswordValidationError.REQUIRED, PasswordValidator.validateForLogin("   "))
        assertNull(PasswordValidator.validateForLogin("short"))
        assertNull(PasswordValidator.validateForLogin("123456"))
        assertNull(PasswordValidator.validateForLogin("User123!"))
    }
}
