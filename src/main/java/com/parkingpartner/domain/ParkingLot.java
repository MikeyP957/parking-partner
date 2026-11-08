package com.parkingpartner.domain;

import java.util.List;
import java.util.Optional;

public record ParkingLot(String id, List<Level> levels) {

    public ParkingLot {
        // Defensive copy: callers can't add or remove levels later. Also rejects a null list.
        levels = List.copyOf(levels);
    }

    /**
     * Smallest available spot that fits the vehicle, across all levels.
     */
    public Optional<Spot> findSpot(Vehicle vehicle) {
        throw new UnsupportedOperationException("TODO");
    }

    public Spot park(Vehicle vehicle) {
        throw new UnsupportedOperationException("TODO");
    }

    public void release(Spot spot) {
        throw new UnsupportedOperationException("TODO");
    }
}
