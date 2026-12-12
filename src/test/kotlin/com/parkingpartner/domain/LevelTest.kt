package com.parkingpartner.domain

import com.parkingpartner.domain.SpotSize.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.util.*

class LevelTest {

    @Test
    fun `finds a Small spot with motorcycle`() {
        val level = level(1, MEDIUM, SMALL, SMALL, LARGE)
        val motorcycle = motorcycle()
        val spot = level.findSpot(motorcycle)
        assertThat(spot.get().size).isEqualTo(SMALL)
    }

    @Test
    fun `finds a medium spot for motorcycle when small spots occupied`() {
        val level = level(1, SMALL, MEDIUM, LARGE)
        val motorcycle1 = motorcycle()
        level.findSpot(motorcycle1).get().park(motorcycle1)

        val motorcycle2 = motorcycle(plate("ASK123"))
        val spot2 = level.findSpot(motorcycle2).get()

        assertThat(spot2.size).isEqualTo(MEDIUM)
    }

    @Test
    fun `car finds nothing on a level with only small spots`() {
        val level = level(1, SMALL, SMALL)
        assertThat(level.findSpot(car())).isEmpty()
    }

    @Test
    fun `a car gets a medium sized spot`() {
        val level = level(1, LARGE, MEDIUM, LARGE)
        val spot = level.findSpot(car()).get()

        assertThat(spot.size).isEqualTo(MEDIUM)
    }

    @Test
    fun `a car gets a large sized spot when Medium is not available`() {
        val level = level(1, LARGE, LARGE, MEDIUM)
        level.findSpot(car()).get().park(car())
        val spot = level.findSpot(car(plate("DEF456"))).get()

        assertThat(spot.size).isEqualTo(LARGE)
    }

    @Test
    fun `a truck gets a large spot`() {
        val level = level(1, SMALL, MEDIUM, LARGE)
        val spot = level.findSpot(truck()).get()

        assertThat(spot.size).isEqualTo(LARGE)
    }

    @Test
    fun `a truck cannot find a spot when only medium or small spot is available`() {
        val level = level(1, SMALL, MEDIUM, SMALL)
        assertThat(level.findSpot(truck())).isEmpty()
    }

    @Test
    fun `spot get spot grabs by lowest id first`() {
        val level = Level(1, listOf(spot(SMALL, "L1-S3"), spot(SMALL, "L1-S1"), spot(SMALL, "L1-S2")))
        val spot1 = level.findSpot(motorcycle()).get()

        assertThat(spot1.id).isEqualTo("L1-S1")
    }

    @Test
    fun `motorcycle finds nothing on a level when large sizes not allowed`() {
        val level = level(1, LARGE, LARGE, MEDIUM)
        val allowedSizes = EnumSet.of(SMALL, MEDIUM)
        val occupiedSpot = level.findSpot(car()).get()
        occupiedSpot.park(car())

        assertThat(level.findSpot(motorcycle(), allowedSizes)).isEmpty()
    }
}