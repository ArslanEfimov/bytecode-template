package org.example.analysis;

import org.example.analysis.impl.MethodOverrideAnalyzer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.AccessFlag;
import java.util.Map;

import static org.example.util.TestClasses.*;
import static org.junit.jupiter.api.Assertions.*;

class MethodOverrideAnalyzerTest {

    private final MethodOverrideAnalyzer analyzer = new MethodOverrideAnalyzer();

    @Test
    void countsOverridesWithoutOverloadsPrivateAndStaticMethods() throws IOException {
        var result = analyzer.analyze(load("MethodParent", "MethodChild"));

        assertEquals(
                Map.of(
                        name("MethodParent"), 0,
                        name("MethodChild"), 1
                ),
                result.overriddenMethodCounts()
        );

        assertEquals(
                0.5,
                result.averageOverriddenMethodCount(),
                1e-9
        );
    }

    @Test
    void doesNotCountInheritedMethodsWithoutDeclaration() throws IOException {
        var result = analyzer.analyze(load("MethodParent", "MethodInherited"));

        assertEquals(
                Map.of(
                        name("MethodParent"), 0,
                        name("MethodInherited"), 0
                ),
                result.overriddenMethodCounts()
        );

        assertEquals(
                0.0,
                result.averageOverriddenMethodCount(),
                1e-9
        );
    }

    @Test
    void countsSharedInterfaceMethodOnce() throws IOException {
        var result = analyzer.analyze(load("Task", "TaskAlias", "AnotherTask", "TaskImpl"));

        assertEquals(
                Map.of(name("TaskImpl"), 1),
                result.overriddenMethodCounts()
        );

        assertEquals(
                1.0,
                result.averageOverriddenMethodCount(),
                1e-9
        );
    }

    @Test
    void handlesGenericsWithoutCountingBridgeTwice() throws IOException {
        var classes = load("Processor", "StringProcessor");

        boolean hasBridge = classes.get(name("StringProcessor"))
                .methods()
                .stream()
                .anyMatch(method ->
                        method.flags().has(AccessFlag.BRIDGE)
                );

        assertTrue(hasBridge);

        var result = analyzer.analyze(classes);

        assertEquals(
                Map.of(name("StringProcessor"), 1),
                result.overriddenMethodCounts()
        );

        assertEquals(
                1.0,
                result.averageOverriddenMethodCount(),
                1e-9
        );
    }

    @Test
    void handlesCovariantReturnType() throws IOException {
        var result = analyzer.analyze(load("NumberParent", "IntegerChild"));

        assertEquals(
                Map.of(
                        name("NumberParent"), 0,
                        name("IntegerChild"), 1
                ),
                result.overriddenMethodCounts()
        );

        assertEquals(
                0.5,
                result.averageOverriddenMethodCount(),
                1e-9
        );
    }

    @Test
    void handlesPackagePrivateOverride() throws IOException {
        var result = analyzer.analyze(load("PackageParent", "PackageChild"));

        assertEquals(
                Map.of(
                        name("PackageParent"), 0,
                        name("PackageChild"), 1
                ),
                result.overriddenMethodCounts()
        );

        assertEquals(
                0.5,
                result.averageOverriddenMethodCount(),
                1e-9
        );
    }

    @Test
    void ignoresUnavailableAncestors() throws IOException {
        var result = analyzer.analyze(load("MethodChild"));

        assertEquals(
                Map.of(name("MethodChild"), 0),
                result.overriddenMethodCounts()
        );

        assertEquals(
                0.0,
                result.averageOverriddenMethodCount(),
                1e-9
        );
    }

    @Test
    void handlesEmptyInput() {
        var result = analyzer.analyze(Map.of());

        assertTrue(result.overriddenMethodCounts().isEmpty());

        assertEquals(
                0.0,
                result.averageOverriddenMethodCount(),
                1e-9
        );
    }
}