package org.example.analysis.impl;

import org.example.analysis.Analyzer;
import org.example.model.*;

import java.lang.classfile.ClassModel;
import java.util.Map;

public class ProjectAnalyzer implements Analyzer<AnalysisReport> {

    private final Analyzer<InheritanceMetrics> inheritanceAnalyzer = new InheritanceAnalyzer();

    private final Analyzer<FieldsMetrics> fieldsAnalyzer = new FieldsAnalyzer();

    private final Analyzer<AbcMetrics> abcAnalyzer = new AbcAnalyzer();

    private final Analyzer<MethodOverrideMetrics> methodOverrideAnalyzer = new MethodOverrideAnalyzer();

    @Override
    public AnalysisReport analyze(Map<String, ClassModel> classes) {
        return new AnalysisReport(
                inheritanceAnalyzer.analyze(classes),
                fieldsAnalyzer.analyze(classes),
                abcAnalyzer.analyze(classes),
                methodOverrideAnalyzer.analyze(classes)
        );
    }
}
