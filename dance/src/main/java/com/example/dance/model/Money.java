package com.example.dance.model;

import java.util.Objects;

/** Immutable money class stored in cents. Demonstrates defensive copying and immutability. */
public final class Money {
    private final long cents;

    public Money(long cents) {
        if (cents < 0) throw new IllegalArgumentException("Negative money");
        this.cents = cents;
    }

    public Money add(Money other) {
        Objects.requireNonNull(other);
        return new Money(Math.addExact(this.cents, other.cents));
    }

    public Money subtract(Money other) {
        Objects.requireNonNull(other);
        long result = Math.subtractExact(this.cents, other.cents);
        if (result < 0) throw new IllegalArgumentException("Negative result");
        return new Money(result);
    }

    public long toCents() { return cents; }

    @Override
    public String toString() {
        return String.format("%d.%02d", cents / 100, cents % 100);
    }
}