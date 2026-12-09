package org.example.analysis;

import org.example.analysis.impl.AbcAnalyzer;
import org.example.model.AbcVector;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Map;

import static org.example.util.TestClasses.*;
import static org.junit.jupiter.api.Assertions.*;

class AbcAnalyzerTest {

    private final AbcAnalyzer analyzer = new AbcAnalyzer();

    @Test
    void countsAssignmentsWithoutIinc() throws IOException {
        var result = analyzer.analyze(load("Assignments"));

        assertAbc(
                result.classMetrics().get(name("Assignments")),
                2, 1, 0
        );
    }

    @Test
    void countsLoopConditionWithoutGoto() throws IOException {
        var result = analyzer.analyze(load("Loop"));

        assertAbc(result.projectMetrics(), 3, 1, 1);
    }

    @Test
    void countsMethodCalls() throws IOException {
        var result = analyzer.analyze(load("Calls"));

        assertAbc(result.projectMetrics(), 0, 4, 0);
    }

    @Test
    void countsEachSwitchOnce() throws IOException {
        var result = analyzer.analyze(load("DenseSwitch", "SparseSwitch"));

        assertAbc(
                result.classMetrics().get(name("DenseSwitch")),
                0, 1, 1
        );

        assertAbc(
                result.classMetrics().get(name("SparseSwitch")),
                0, 1, 1
        );

        assertAbc(result.projectMetrics(), 0, 2, 2);
    }

    @Test
    void countsInvokedynamicAndLambdaBody() throws IOException {
        var result = analyzer.analyze(load("LambdaExample"));

        assertAbc(result.projectMetrics(), 0, 3, 0);
    }

    @Test
    void countsStaticInitializer() throws IOException {
        var result = analyzer.analyze(load("Initializers"));

        assertAbc(result.projectMetrics(), 0, 2, 0);
    }

    @Test
    void handlesMethodsWithoutCodeAndInterfaceBodies() throws IOException {

        var result = analyzer.analyze(load("Task", "DefaultCalls", "NativeExample"));

        assertAbc(
                result.classMetrics().get(name("Task")),
                0, 0, 0
        );

        assertAbc(
                result.classMetrics().get(name("DefaultCalls")),
                0, 1, 0
        );

        assertAbc(
                result.classMetrics().get(name("NativeExample")),
                0, 1, 0
        );
    }

    @Test
    void aggregatesComponentsBeforeCalculatingValue() throws IOException {

        var result = analyzer.analyze(load("Assignments", "Calls"));

        assertAbc(result.projectMetrics(), 2, 5, 0);
    }

    @Test
    void handlesEmptyInput() {
        var result = analyzer.analyze(Map.of());

        assertTrue(result.classMetrics().isEmpty());
        assertAbc(result.projectMetrics(), 0, 0, 0);
    }

    private void assertAbc(AbcVector actual, long a, long b, long c) {
        assertNotNull(actual);
        assertEquals(a, actual.a());
        assertEquals(b, actual.b());
        assertEquals(c, actual.c());

        double expectedValue = Math.sqrt((double) a * a + (double) b * b + (double) c * c);

        assertEquals(expectedValue, actual.value(), 1e-9);
    }
}