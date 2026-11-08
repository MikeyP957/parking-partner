package com.parkingpartner.domain;

import java.util.List;
import java.util.Optional;

public record Level(int floor, List<Spot> spots) {

    public Level {
        // Defensive copy: callers can't add or remove spots later. Also rejects a null list.
        spots = List.copyOf(spots);
    }

    public Optional<Spot> findSpot(Vehicle vehicle) {
        throw new UnsupportedOperationException("TODO");
    }
}
