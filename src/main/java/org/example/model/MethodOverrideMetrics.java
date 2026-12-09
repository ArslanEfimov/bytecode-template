package org.example.model;

import java.util.Map;

public record MethodOverrideMetrics(
        Map<String, Integer> overriddenMethodCounts,
        double averageOverriddenMethodCount
) {
}
