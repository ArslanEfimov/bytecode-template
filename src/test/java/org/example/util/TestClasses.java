package org.example.util;

import java.io.IOException;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.util.HashMap;
import java.util.Map;

public final class TestClasses {

    private static final String PREFIX = "org/example/fixtures/TestFixtures$";

    private TestClasses() {}

    public static String name(String simpleName) { return PREFIX + simpleName; }

    public static Map<String, ClassModel> load(String... simpleNames) throws IOException {
        Map<String, ClassModel> result = new HashMap<>();
        ClassFile classFile = ClassFile.of();
        for (String simpleName : simpleNames) {
            String name = name(simpleName);
            try (InputStream input = TestClasses.class.getResourceAsStream("/" + name + ".class")) {
                if (input == null) throw new IOException("Test class not found: " + name);
                result.put(name, classFile.parse(input.readAllBytes()));
            }
        }
        return result;
    }
}
