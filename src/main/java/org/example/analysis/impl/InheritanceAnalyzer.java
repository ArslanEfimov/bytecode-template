package org.example.analysis.impl;

import org.example.analysis.Analyzer;
import org.example.model.InheritanceMetrics;

import java.lang.classfile.ClassModel;
import java.lang.classfile.constantpool.ClassEntry;
import java.lang.reflect.AccessFlag;
import java.util.*;

public class InheritanceAnalyzer implements Analyzer<InheritanceMetrics> {

    @Override
    public InheritanceMetrics analyze(Map<String, ClassModel> classes) {
        Map<String, Integer> depths = new HashMap<>();

        int maxDepth = 0;
        long totalDepth = 0;

        for (ClassModel model : classes.values()) {
            if (model.flags().has(AccessFlag.INTERFACE)) {
                continue;
            }

            String name = model.thisClass().asInternalName();
            int depth = calculateDepth(model, classes);

            depths.put(name, depth);
            maxDepth = Math.max(maxDepth, depth);
            totalDepth += depth;
        }

        double averageDepth = depths.isEmpty() ? 0.0 : (double) totalDepth / depths.size();

        return new InheritanceMetrics(depths, maxDepth, averageDepth);
    }

    private int calculateDepth(ClassModel model, Map<String, ClassModel> classes) {
        int depth = 0;
        ClassModel current = model;
        Set<String> visited = new HashSet<>();

        while (true) {
            String name = current.thisClass().asInternalName();

            if (!visited.add(name)) {
                throw new IllegalArgumentException("Cyclic inheritance: " + name);
            }

            Optional<ClassEntry> superclass = current.superclass();

            if (superclass.isEmpty()) {
                return depth;
            }

            String parentName = superclass.get().asInternalName();
            ClassModel parent = classes.get(parentName);

            if (parent == null) {
                return depth;
            }

            depth++;
            current = parent;
        }
    }
}
