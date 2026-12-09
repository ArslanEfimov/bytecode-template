package org.example.bytecode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class JarScannerTest {

    private final JarScanner scanner = new JarScanner();

    @Test
    void readsSampleJar() throws IOException {
        var classes = scanner.scan(Path.of("src/main/resources/sample.jar"));

        assertEquals(10, classes.size());
        assertTrue(classes.containsKey("X"));
        assertTrue(classes.containsKey("Point"));
        assertTrue(classes.containsKey("Y"));
    }

    @Test
    void rejectsMissingFile() {
        assertThrows(
                IOException.class,
                () -> scanner.scan(Path.of("src/main/resources/missing.jar"))
        );
    }
}