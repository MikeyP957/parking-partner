package com.parkingpartner.domain;

import java.util.Locale;
import java.util.Objects;

public record LicensePlate(String jurisdiction, String number) {
    public LicensePlate {
        Objects.requireNonNull(jurisdiction, "Jurisdiction must not be null");
        Objects.requireNonNull(number, "License plate number cannot be null");
        number = number.replaceAll("[^a-zA-Z0-9]", "").toUpperCase(Locale.ROOT);

        // " us_wa " / "US WA" / "us-wa" -> "US-WA"
        jurisdiction = jurisdiction.trim().toUpperCase(Locale.ROOT).replaceAll("[\\s_-]+", "-");
        if (!jurisdiction.matches("[A-Z]{2}-[A-Z]{2}")) {
            throw new IllegalArgumentException("Jurisdiction must look like US-WA: " + jurisdiction);
        }

        if (!number.matches("[A-Z0-9]+")) {
            throw new IllegalArgumentException("License plate number must contain letters or digits");
        }
    }
}
