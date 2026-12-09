package org.example.integration;

import org.example.analysis.impl.ProjectAnalyzer;
import org.example.bytecode.JarScanner;
import org.example.output.impl.JsonReportPrinter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SampleJarIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void analyzesSampleJarAndSavesJson() throws IOException {
        var classes = new JarScanner().scan(
                Path.of("src/main/resources/sample.jar")
        );

        var report = new ProjectAnalyzer().analyze(classes);

        Path output = tempDir.resolve("sample-report.json");
        new JsonReportPrinter(output).print(report);

        assertTrue(Files.isRegularFile(output));

        var json = JsonMapper.builder()
                .build()
                .readTree(Files.readString(output));

        assertEquals(10, classes.size());

        var inheritance = json.get("inheritance");

        assertEquals(8, inheritance.get("depths").size());
        assertEquals(1, inheritance.get("maxDepth").asInt());
        assertEquals(
                0.625,
                inheritance.get("averageDepth").asDouble(),
                1e-9
        );

        assertEquals(
                0.875,
                json.get("fields").get("averageFieldCount").asDouble(),
                1e-9
        );

        assertEquals(
                0.75,
                json.get("methodOverrides")
                        .get("averageOverriddenMethodCount")
                        .asDouble(),
                1e-9
        );

        var abc = json.get("abc").get("projectMetrics");

        assertEquals(6, abc.get("a").asLong());
        assertEquals(35, abc.get("b").asLong());
        assertEquals(7, abc.get("c").asLong());
        assertEquals(
                Math.sqrt(1310),
                abc.get("value").asDouble(),
                1e-9
        );

        assertEquals(
                10,
                json.get("abc").get("classMetrics").size()
        );

        assertEquals(
                1,
                inheritance.get("depths").get("Point").asInt()
        );

        assertEquals(
                1,
                json.get("fields")
                        .get("fieldCounts")
                        .get("Point")
                        .asInt()
        );

        assertEquals(
                1,
                json.get("methodOverrides")
                        .get("overriddenMethodCounts")
                        .get("Point")
                        .asInt()
        );
    }
}