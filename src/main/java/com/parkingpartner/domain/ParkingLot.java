package com.parkingpartner.domain;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public record ParkingLot(String id, List<Level> levels) {

    private static final Set<SpotSize> REGULAR_SIZES = EnumSet.of(SpotSize.SMALL, SpotSize.MEDIUM);
    private static final Set<SpotSize> LARGE_SIZES = EnumSet.of(SpotSize.LARGE);

    public ParkingLot {
        // Copy and sort by floor, so findSpot can walk levels in order. The result is immutable,
        // and List.copyOf rejects a null list or null levels before the sort.
        levels = List.copyOf(levels).stream().sorted(Comparator.comparing(Level::floor)).toList();
    }

    /**
     * Picks a spot for the vehicle by the rule in ADR 0002 (docs/adr/0002-spot-selection.md):
     * <ol>
     *   <li>SMALL and MEDIUM spots only, lowest level first. If the next level up has a strictly
     *       smaller spot that fits, it wins; the lookahead goes one level only.</li>
     *   <li>Only if pass 1 finds nothing anywhere: the lowest-level LARGE spot.</li>
     * </ol>
     * Does not park the vehicle or change any spot.
     *
     * @return the chosen spot, or empty when nothing fits (a full lot is a normal result here;
     *         {@link #park} is the one that throws)
     */
    public Optional<Spot> findSpot(Vehicle vehicle) {

        for (int i = 0; i < levels.size(); i++) {
            var spot = levels.get(i).findSpot(vehicle, REGULAR_SIZES);
            if (spot.isEmpty()) {
                continue;
            }

            var nextSpot = i < levels.size() - 1
                    ? levels.get(i + 1).findSpot(vehicle, REGULAR_SIZES)
                    : Optional.<Spot>empty();
            boolean chooseNextLevel = nextSpot.isPresent()
                    && nextSpot.get().getSize().compareTo(spot.get().getSize()) < 0;
            return chooseNextLevel ? nextSpot : spot;
        }

        return levels.stream()
                .map(level -> level.findSpot(vehicle, LARGE_SIZES))
                .flatMap(Optional::stream)
                .findFirst();

    }

    public Spot park(Vehicle vehicle) {
        throw new UnsupportedOperationException("TODO");
    }

    public void release(Spot spot) {
        throw new UnsupportedOperationException("TODO");
    }
}
