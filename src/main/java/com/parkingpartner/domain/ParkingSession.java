package com.parkingpartner.domain;

import java.math.BigDecimal;
import java.time.Instant;

public class ParkingSession {

    private final Vehicle vehicle;
    private final Spot spot;
    private final Instant entryTime;
    private Instant exitTime;
    private BigDecimal fee;

    public ParkingSession(Vehicle vehicle, Spot spot, Instant entryTime) {
        this.vehicle = vehicle;
        this.spot = spot;
        this.entryTime = entryTime;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Spot getSpot() {
        return spot;
    }

    public Instant getEntryTime() {
        return entryTime;
    }

    public Instant getExitTime() {
        return exitTime;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void close(Instant exitTime, PricingStrategy pricing) {
        throw new UnsupportedOperationException("TODO");
    }
}
