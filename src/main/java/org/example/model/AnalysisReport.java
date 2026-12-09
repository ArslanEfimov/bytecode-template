package org.example.model;

public record AnalysisReport(
        InheritanceMetrics inheritance,
        FieldsMetrics fields,
        AbcMetrics abc,
        MethodOverrideMetrics methodOverrides
) {
}
