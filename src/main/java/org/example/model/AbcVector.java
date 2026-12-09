package org.example.model;

public record AbcVector(
        long a,
        long b,
        long c,
        double value
) {
    public AbcVector(long a, long b, long c) {
        this(a, b, c, Math.hypot(Math.hypot(a, b), c));
    }
}
