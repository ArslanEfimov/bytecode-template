package org.example.model;

import java.util.Map;

public record InheritanceMetrics(
        Map<String, Integer> depths,
        int maxDepth,
        double averageDepth
) {
}
