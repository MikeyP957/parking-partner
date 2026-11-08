package com.parkingpartner.domain;

import java.math.BigDecimal;
import java.time.Instant;

public interface PricingStrategy {

    BigDecimal calculateFee(VehicleType vehicleType, Instant entryTime, Instant exitTime);
}
