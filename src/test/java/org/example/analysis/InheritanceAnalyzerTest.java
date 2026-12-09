package org.example.analysis;

import org.example.analysis.impl.InheritanceAnalyzer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

import static org.example.util.TestClasses.*;
import static org.junit.jupiter.api.Assertions.*;

class InheritanceAnalyzerTest {

    private final InheritanceAnalyzer analyzer = new InheritanceAnalyzer();

    @Test
    void calculatesDepthsAndAverage() throws IOException {
        var result = analyzer.analyze(load("Root", "Child", "Grandchild", "Empty"));

        assertEquals(
                Map.of(
                        name("Root"), 0,
                        name("Child"), 1,
                        name("Grandchild"), 2,
                        name("Empty"), 0
                ),
                result.depths()
        );

        assertEquals(2, result.maxDepth());
        assertEquals(0.75, result.averageDepth(), 1e-9);
    }

    @Test
    void stopsAtMissingParent() throws IOException {
        var result = analyzer.analyze(load("Child", "Grandchild"));

        assertEquals(
                Map.of(
                        name("Child"), 0,
                        name("Grandchild"), 1
                ),
                result.depths()
        );

        assertEquals(1, result.maxDepth());
        assertEquals(0.5, result.averageDepth(), 1e-9);
    }

    @Test
    void excludesInterfaces() throws IOException {
        var result = analyzer.analyze(load("Root", "Child", "Marker"));

        assertEquals(
                Map.of(
                        name("Root"), 0,
                        name("Child"), 1
                ),
                result.depths()
        );

        assertEquals(0.5, result.averageDepth(), 1e-9);
    }

    @Test
    void includesSpecialClasses() throws IOException {
        var result = analyzer.analyze(load("AbstractBase", "Point", "Status"));

        assertEquals(
                Map.of(
                        name("AbstractBase"), 0,
                        name("Point"), 0,
                        name("Status"), 0
                ),
                result.depths()
        );

        assertEquals(0, result.maxDepth());
        assertEquals(0.0, result.averageDepth(), 1e-9);
    }

    @Test
    void handlesEmptyInput() {
        var result = analyzer.analyze(Map.of());

        assertTrue(result.depths().isEmpty());
        assertEquals(0, result.maxDepth());
        assertEquals(0.0, result.averageDepth(), 1e-9);
    }

    @Test
    void handlesInterfacesOnly() throws IOException {
        var result = analyzer.analyze(load("Marker"));

        assertTrue(result.depths().isEmpty());
        assertEquals(0, result.maxDepth());
        assertEquals(0.0, result.averageDepth(), 1e-9);
    }
}