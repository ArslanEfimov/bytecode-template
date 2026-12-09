package org.example.model;

import java.util.Map;

public record AbcMetrics(
        Map<String, AbcVector> classMetrics,
        AbcVector projectMetrics
) {
}
