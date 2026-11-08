package com.parkingpartner.domain

import com.parkingpartner.domain.SpotSize.SMALL
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class SpotTest {

    @Test
    fun `new spot is available`() {
        assertThat(spot().isAvailable).isTrue()
    }

    @Test
    fun `spot is unavailable after parking`() {
        val spot = spot()
        spot.park(car())

        assertThat(spot.isAvailable).isFalse()
    }

    @Test
    fun `parking in an occupied spot throws`() {
        val spot = spot(SMALL)
        spot.park(motorcycle())

        assertThatThrownBy { spot.park(motorcycle(plate("ABD245"))) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessageContaining("occupied")
    }

    @Test
    fun `parking a vehicle that does not fit throws`() {
        val spot = spot(SMALL)

        assertThatThrownBy { spot.park(car()) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessageContaining("too big")
    }

    // Decided: being occupied is checked before size, so this is the "occupied" error.
    @Test
    fun `parking a vehicle that does not fit in an occupied spot throws occupied`() {
        val spot = spot(SMALL)
        spot.park(motorcycle())

        assertThatThrownBy { spot.park(truck(plate("ABD245"))) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessageContaining("occupied")
    }

    @ParameterizedTest(name = "{0} in a {1} spot fits: {2}")
    @CsvSource(
        "MOTORCYCLE, SMALL, true",
        "MOTORCYCLE, MEDIUM, true",
        "MOTORCYCLE, LARGE, true",
        "CAR,        SMALL, false",
        "CAR,        MEDIUM, true",
        "CAR,        LARGE, true",
        "TRUCK,      SMALL, false",
        "TRUCK,      MEDIUM, false",
        "TRUCK,      LARGE, true"
    )
    fun `canFit follows the size rules`(type: VehicleType, size: SpotSize, expected: Boolean) {
        val spot = spot(size)
        val vehicle = vehicle(type)

        assertThat(spot.canFit(vehicle)).isEqualTo(expected)
    }

    @Test
    fun `spot is available again after release`() {
        val spot = spot()
        spot.park(car())
        assertThat(spot.isAvailable).isFalse()

        spot.release()

        assertThat(spot.isAvailable).isTrue()
    }

    @Test
    fun `releasing an empty spot throws`() {
        assertThatThrownBy { spot().release() }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessageContaining("is available")
    }
}
