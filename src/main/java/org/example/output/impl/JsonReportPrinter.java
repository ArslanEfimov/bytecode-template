package org.example.output.impl;

import org.example.model.AnalysisReport;
import org.example.output.ReportPrinter;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectWriter;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonReportPrinter implements ReportPrinter {

    private final Path outputJson;

    private final ObjectWriter writer = JsonMapper.builder()
            .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
            .build()
            .writerWithDefaultPrettyPrinter();

    public JsonReportPrinter(Path outputJson) {
        this.outputJson = outputJson.toAbsolutePath().normalize();
    }

    @Override
    public void print(AnalysisReport report) throws IOException {
        Path parent = outputJson.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try {
            writer.writeValue(outputJson, report);
        } catch (JacksonException exception) {
            throw new IOException("Cannot write JSON report: " + outputJson, exception);
        }
    }
}
