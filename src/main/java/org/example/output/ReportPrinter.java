package org.example.output;

import org.example.model.AnalysisReport;

import java.io.IOException;

public interface ReportPrinter {

    void print(AnalysisReport report) throws IOException;
}
