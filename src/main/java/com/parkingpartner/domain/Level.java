package com.parkingpartner.domain;

import java.util.*;

public record Level(int floor, List<Spot> spots) {

    public Level {
        // Defensive copy: callers can't add or remove spots later. Also rejects a null list.
        spots = List.copyOf(spots);
    }

    public Optional<Spot> findSpot(Vehicle vehicle) {
        return findSpot(vehicle, EnumSet.allOf(SpotSize.class));
    }

    public Optional<Spot> findSpot(Vehicle vehicle, Set<SpotSize> allowedSizes) {
        return spots.stream().filter(spot -> vehicleCanPark(spot, vehicle, allowedSizes)).min(Comparator.comparing(Spot::getSize).thenComparing(Spot::getId));
    }

    private boolean vehicleCanPark(Spot potentialSpot, Vehicle vehicle, Set<SpotSize> allowedSizes) {
        return potentialSpot.isAvailable() && potentialSpot.canFit(vehicle) && allowedSizes.contains(potentialSpot.getSize());
    }
}
