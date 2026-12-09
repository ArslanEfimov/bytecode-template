package org.example.analysis.impl;

import org.example.analysis.Analyzer;
import org.example.model.FieldsMetrics;

import java.lang.classfile.ClassModel;
import java.lang.reflect.AccessFlag;
import java.util.HashMap;
import java.util.Map;

public class FieldsAnalyzer implements Analyzer<FieldsMetrics> {

    @Override
    public FieldsMetrics analyze(Map<String, ClassModel> classes) {
        Map<String, Integer> fieldCounts = new HashMap<>();
        long totalFields = 0;

        for (ClassModel model : classes.values()) {
            if (model.flags().has(AccessFlag.INTERFACE)) {
                continue;
            }

            String name = model.thisClass().asInternalName();
            int count = model.fields().size();

            fieldCounts.put(name, count);
            totalFields += count;
        }

        double averageFieldCount = fieldCounts.isEmpty() ? 0.0 : (double) totalFields / fieldCounts.size();

        return new FieldsMetrics(fieldCounts, averageFieldCount);
    }
}
