package org.example.bytecode;

import java.io.IOException;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class JarScanner {

    public Map<String, ClassModel> scan(Path path) throws IOException {
        Map<String, ClassModel> classes = new HashMap<>();
        ClassFile classFile = ClassFile.of();

        try (JarFile jar = new JarFile(path.toFile())) {
            Enumeration<JarEntry> entries = jar.entries();

            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();

                if (entry.isDirectory() || !entryName.endsWith(".class") || entryName.startsWith("META-INF/versions/")) {
                    continue;
                }

                try (InputStream input = jar.getInputStream(entry)) {
                    ClassModel model = classFile.parse(input.readAllBytes());
                    String name = model.thisClass().asInternalName();

                    if (name.equals("module-info") || name.equals("package-info") || name.endsWith("/package-info")) {
                        continue;
                    }

                    if (classes.putIfAbsent(name, model) != null) {
                        throw new IOException("Duplicate class name in JAR: " + name);
                    }
                } catch (IllegalArgumentException exception) {
                    throw new IOException("Class parsing error: " + entryName, exception);
                }
            }
        }

        return Map.copyOf(classes);
    }
}
