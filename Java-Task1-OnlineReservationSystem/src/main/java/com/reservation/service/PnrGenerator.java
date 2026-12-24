package com.reservation.service;

import java.security.SecureRandom;

/**
 * Generates random 10-digit numeric PNR strings.
 */
public class PnrGenerator {
    private static final long MIN_PNR = 1_000_000_000L;
    private static final long SPAN = 9_000_000_000L;

    private final SecureRandom random;

    public PnrGenerator() {
        this(new SecureRandom());
    }

    public PnrGenerator(SecureRandom random) {
        this.random = random;
    }

    public String generate() {
        long value = MIN_PNR + Math.floorMod(random.nextLong(), SPAN);
        return Long.toString(value);
    }
}
