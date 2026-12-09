package org.example.output.impl;

import org.example.model.AbcVector;
import org.example.model.AnalysisReport;
import org.example.output.ReportPrinter;

import java.util.Locale;
import java.util.Objects;
import java.util.TreeSet;

public class ConsoleReportPrinter implements ReportPrinter {

    @Override
    public void print(AnalysisReport report) {
        printSummary(report);
        printDetails(report);
    }

    private void printSummary(AnalysisReport report) {
        System.out.println("Project metrics:");

        System.out.printf("Classes: %d%n", report.inheritance().depths().size());
        System.out.printf("Max depth: %d%n", report.inheritance().maxDepth());
        System.out.printf(Locale.ROOT, "Average depth: %.4f%n", report.inheritance().averageDepth());
        System.out.printf(Locale.ROOT, "Average fields: %.4f%n", report.fields().averageFieldCount());
        System.out.printf(Locale.ROOT, "Average overridden methods: %.4f%n", report.methodOverrides().averageOverriddenMethodCount());

        AbcVector abc = report.abc().projectMetrics();

        System.out.printf(Locale.ROOT, "ABC: A=%d, B=%d, C=%d, value=%.4f%n", abc.a(), abc.b(), abc.c(), abc.value());
    }

    private void printDetails(AnalysisReport report) {
        System.out.println();
        System.out.println("Per-type metrics (- means not applicable):");

        var names = new TreeSet<>(report.abc().classMetrics().keySet());

        for (String name : names) {
            AbcVector abc = report.abc().classMetrics().get(name);

            String depth = Objects.toString(report.inheritance().depths().get(name), "-");
            String fields = Objects.toString(report.fields().fieldCounts().get(name), "-");
            String overrides = Objects.toString(report.methodOverrides()
                            .overriddenMethodCounts().get(name), "-"
            );

            System.out.printf(Locale.ROOT,
                    "%n%s%n"
                            + "  depth=%s fields=%s overrides=%s%n"
                            + "  A=%d B=%d C=%d ABC=%.4f%n",
                    name.replace('/', '.'),
                    depth,
                    fields,
                    overrides,
                    abc.a(),
                    abc.b(),
                    abc.c(),
                    abc.value()
            );
        }
    }
}