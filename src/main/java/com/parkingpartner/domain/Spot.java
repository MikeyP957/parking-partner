package com.parkingpartner.domain;

public class Spot {

    private final String id;
    private final SpotSize size;
    private Vehicle occupiedBy;

    public Spot(String id, SpotSize size) {
        this.id = id;
        this.size = size;
    }

    public String getId() {
        return id;
    }

    public SpotSize getSize() {
        return size;
    }

    public boolean isAvailable() {
        return occupiedBy == null;
    }

    public boolean canFit(Vehicle vehicle) {
        return switch (vehicle.type()) {
            case MOTORCYCLE -> true;
            case CAR -> size != SpotSize.SMALL;
            case TRUCK -> size == SpotSize.LARGE;
        };
    }

    public void park(Vehicle vehicle) {
        if (!isAvailable()) {
            throw new IllegalStateException("Spot %s is already occupied".formatted(id));
        }
        if (!canFit(vehicle)) {
            throw new IllegalArgumentException("%s %s %s (vehicle id %s) is too big for %s spot %s".formatted(
                    vehicle.type(), vehicle.licensePlate().jurisdiction(), vehicle.licensePlate().number(),
                    vehicle.id(), size, id));
        }
        occupiedBy = vehicle;
    }

    public void release() {
        if (isAvailable()) {
            throw new IllegalStateException("%s is available and cannot be released".formatted(
                    id
            ));
        }
        occupiedBy = null;
    }

}
