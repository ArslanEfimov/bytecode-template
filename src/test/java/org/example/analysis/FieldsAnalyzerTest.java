package org.example.analysis;

import org.example.analysis.impl.FieldsAnalyzer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

import static org.example.util.TestClasses.*;
import static org.junit.jupiter.api.Assertions.*;

class FieldsAnalyzerTest {

    private final FieldsAnalyzer analyzer = new FieldsAnalyzer();

    @Test
    void countsOnlyDeclaredFields() throws IOException {
        var result = analyzer.analyze(load("FieldsBase", "FieldsChild", "Empty"));

        assertEquals(
                Map.of(
                        name("FieldsBase"), 2,
                        name("FieldsChild"), 1,
                        name("Empty"), 0
                ),
                result.fieldCounts()
        );

        assertEquals(1.0, result.averageFieldCount(), 1e-9);
    }

    @Test
    void countsRecordAndEnumFields() throws IOException {
        var result = analyzer.analyze(load("Point", "Status"));

        assertEquals(
                Map.of(
                        name("Point"), 2,
                        name("Status"), 3
                ),
                result.fieldCounts()
        );

        assertEquals(2.5, result.averageFieldCount(), 1e-9);
    }

    @Test
    void excludesInterfaceConstants() throws IOException {
        var result = analyzer.analyze(load("FieldsBase", "FieldContract"));

        assertEquals(
                Map.of(name("FieldsBase"), 2),
                result.fieldCounts()
        );

        assertEquals(2.0, result.averageFieldCount(), 1e-9);
    }

    @Test
    void handlesEmptyInput() {
        var result = analyzer.analyze(Map.of());

        assertTrue(result.fieldCounts().isEmpty());
        assertEquals(0.0, result.averageFieldCount(), 1e-9);
    }
}