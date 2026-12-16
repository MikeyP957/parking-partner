package com.parkingpartner.domain

import com.parkingpartner.domain.SpotSize.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ParkingLotTest {

    @Test
    fun`skips a level where nothing fits"` () {
        var lot = parkingLot(level(1, SMALL), level(2, MEDIUM))
        val spotLevel2 = lot.findSpot(car(plate("DEF456"))).get()

        assertThat(spotLevel2.id).contains("L2")
        assertThat(spotLevel2.size).isEqualTo(MEDIUM)
    }

    @Test
    fun`car finds medium spot on level 2 when level 1 has only a large spot` () {
        var lot = parkingLot(level(1, LARGE), level(2, MEDIUM))
        val spotLevel2 = lot.findSpot(car(plate("DEF456"))).get()

        assertThat(spotLevel2.id).contains("L2")
        assertThat(spotLevel2.size).isEqualTo(MEDIUM)
    }

    // Was: expects LARGE on level 1. ADR 0002 makes LARGE the last resort for the whole garage.
    @Test
    fun `car gets MEDIUM on level 3 rather than LARGE on level 1`() {
        val lot = parkingLot(level(1, LARGE), level(2, LARGE), level(3, MEDIUM))

        val spot = lot.findSpot(car())

        assertThat(spot.map { it.id }).contains("L3-S1")
    }

    // --- Bug: .get() on an empty Optional ---

    @Test
    fun `lower level wins when the level above has nothing that fits`() {
        val lot = parkingLot(level(1, MEDIUM), level(2, SMALL))

        val spot = lot.findSpot(car())

        assertThat(spot.map { it.id }).contains("L1-S1")
    }

    @Test
    fun `truck gets the lowest-level LARGE`() {
        val lot = parkingLot(level(1, SMALL), level(2, LARGE), level(3, LARGE))

        val spot = lot.findSpot(truck())

        assertThat(spot.map { it.id }).contains("L2-S1")
    }

    // --- Bug: the loop skips a lot with one level ---

    @Test
    fun `a lot with one level finds a spot`() {
        val lot = parkingLot(level(1, MEDIUM))

        val spot = lot.findSpot(car())

        assertThat(spot.map { it.id }).contains("L1-S1")
    }

    // --- LARGE is the last resort (pass 2) ---

    @Test
    fun `motorcycle takes SMALL on level 3 over LARGE on levels 1 and 2`() {
        val lot = parkingLot(level(1, LARGE), level(2, LARGE), level(3, SMALL))

        val spot = lot.findSpot(motorcycle())

        assertThat(spot.map { it.id }).contains("L3-S1")
    }

    @Test
    fun `motorcycle gets the lowest-level LARGE when nothing smaller is free anywhere`() {
        val lot = parkingLot(level(1, LARGE), level(2, LARGE))

        val spot = lot.findSpot(motorcycle())

        assertThat(spot.map { it.id }).contains("L1-S1")
    }

    // --- Level order and ties ---

    @Test
    fun `same size on two levels, the lower level wins`() {
        val lot = parkingLot(level(1, MEDIUM), level(2, MEDIUM))

        val spot = lot.findSpot(car())

        assertThat(spot.map { it.id }).contains("L1-S1")
    }

    @Test
    fun `levels are searched by floor, not by the order they were passed in`() {
        val lot = parkingLot(level(2, MEDIUM), level(1, MEDIUM))

        val spot = lot.findSpot(car())

        assertThat(spot.map { it.id }).contains("L1-S1")
    }

    // --- One-level lookahead ---

    @Test
    fun `lookahead, motorcycle takes SMALL on level 2 over MEDIUM on level 1`() {
        val lot = parkingLot(level(1, MEDIUM), level(2, SMALL))

        val spot = lot.findSpot(motorcycle())

        assertThat(spot.map { it.id }).contains("L2-S1")
    }

    @Test
    fun `lookahead goes one level only, motorcycle takes MEDIUM on level 1 when SMALL is on level 3`() {
        val lot = parkingLot(level(1, MEDIUM), level(2, LARGE), level(3, SMALL))

        val spot = lot.findSpot(motorcycle())

        assertThat(spot.map { it.id }).contains("L1-S1")
    }

    // --- Empty results ---

    @Test
    fun `a full lot finds nothing`() {
        val lot = parkingLot(level(1, MEDIUM), level(2, MEDIUM))
        lot.levels().forEach { level -> level.spots().forEach { it.park(car()) } }

        assertThat(lot.findSpot(car())).isEmpty()
    }

    @Test
    fun `a lot with no levels finds nothing`() {
        val lot = parkingLot()

        assertThat(lot.findSpot(car())).isEmpty()
    }

    @Test
    fun `truck finds nothing when only SMALL and MEDIUM are free`() {
        val lot = parkingLot(level(1, SMALL, MEDIUM), level(2, MEDIUM))

        assertThat(lot.findSpot(truck())).isEmpty()
    }
}
