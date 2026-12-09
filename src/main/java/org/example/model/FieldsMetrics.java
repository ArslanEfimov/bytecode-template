package org.example.model;

import java.util.Map;

public record FieldsMetrics(
        Map<String, Integer> fieldCounts,
        double averageFieldCount
) {
}
