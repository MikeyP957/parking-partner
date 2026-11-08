package com.parkingpartner.domain

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class LicensePlateTest {

    @Test
    fun `plates with the same jurisdiction and number are equal`() {
        val plate1 = LicensePlate("US-WA", "abd-123")
        val plate2 = LicensePlate("US-WA", "abd-123")

        assertThat(plate1).isEqualTo(plate2)
    }

    @Test
    fun `plates that differ only in formatting are equal`() {
        val plate1 = LicensePlate("US-WA", "abd-123")
        val plate2 = LicensePlate("US-WA", "abd123")

        assertThat(plate1).isEqualTo(plate2)
    }

    @Test
    fun `same number in different jurisdictions is not equal`() {
        val washington = LicensePlate("US-WA", "ABC123")
        val oregon = LicensePlate("US-OR", "ABC123")

        assertThat(washington).isNotEqualTo(oregon)
    }

    // Quoted values keep their spaces; unquoted CSV values are trimmed.
    @ParameterizedTest(name = "\"{0}\" normalizes to {1}")
    @CsvSource(
        "US-WA,     US-WA",
        "us-wa,     US-WA",
        "' US WA ', US-WA",
        "us_wa,     US-WA",
        "US--WA,    US-WA",
    )
    fun `jurisdiction is normalized`(input: String, expected: String) {
        val plate = LicensePlate(input, "ABC123")

        assertThat(plate.jurisdiction()).isEqualTo(expected)
    }

    @ParameterizedTest(name = "\"{0}\" is rejected")
    @CsvSource(
        "WA",      // no country
        "USA-WA",  // 3-letter country
        "GB-ENG",  // 3-letter region: outside our 2+2 rule on purpose
        "U1-WA",   // digit in country
        "US-",     // no region
        "''",      // empty string ('' in CsvSource; a bare empty value would be null)
    )
    fun `invalid jurisdiction throws`(input: String) {
        assertThatThrownBy { LicensePlate(input, "ABC123") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("Jurisdiction")
    }

    @Test
    fun `null jurisdiction throws`() {
        assertThatThrownBy { LicensePlate(null, "ABC123") }
            .isInstanceOf(NullPointerException::class.java)
            .hasMessageContaining("Jurisdiction")
    }

    @Test
    fun `blank number throws`() {
        assertThatThrownBy { LicensePlate("US-WA", "---") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("must contain letters or digits")
    }

    @Test
    fun `null number throws`() {
        assertThatThrownBy { LicensePlate("US-WA", null) }
            .isInstanceOf(NullPointerException::class.java)
            .hasMessageContaining("number cannot be null")
    }

    @ParameterizedTest(name = "\"{0}\" normalizes to {1}")
    @CsvSource(
        "MIKEY,   MIKEY",
        "123456,  123456",
        "ABC-123, ABC123",
        "'abc 123', ABC123",
    )
    fun `number is normalized`(input: String, expected: String) {
        val plate = LicensePlate("US-WA", input)

        assertThat(plate.number()).isEqualTo(expected)
    }
}
