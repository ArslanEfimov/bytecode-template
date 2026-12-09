package org.example;

import org.example.analysis.Analyzer;
import org.example.analysis.impl.ProjectAnalyzer;
import org.example.bytecode.JarScanner;
import org.example.cli.CliOptions;
import org.example.model.AnalysisReport;
import org.example.output.ReportPrinter;
import org.example.output.impl.ConsoleReportPrinter;
import org.example.output.impl.JsonReportPrinter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        CliOptions options;

        try {
            options = CliOptions.parse(args);
        } catch (IllegalArgumentException exception) {
            System.err.println("Error: " + exception.getMessage());
            System.err.println(CliOptions.usage());
            System.exit(2);
            return;
        }

        if (options.help()) {
            System.out.println(CliOptions.usage());
            return;
        }

        try {
            Path input = options.inputJar().toAbsolutePath().normalize();

            Path output = options.outputJson().toAbsolutePath().normalize();

            if (input.equals(output) || (Files.exists(output) && Files.isSameFile(input, output))) {
                throw new IllegalArgumentException("JSON output must differ from the input JAR");
            }

            JarScanner scanner = new JarScanner();
            var classes = scanner.scan(input);

            Analyzer<AnalysisReport> analyzer = new ProjectAnalyzer();
            AnalysisReport report = analyzer.analyze(classes);

            List<ReportPrinter> printers = List.of(
                    new ConsoleReportPrinter(),
                    new JsonReportPrinter(output)
            );

            for (ReportPrinter printer : printers) {
                printer.print(report);
            }

            System.out.println("JSON report saved: " + output);

        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Error: " + exception.getMessage());
            System.exit(1);
        }
    }
}