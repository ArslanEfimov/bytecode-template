package org.example.cli;

import java.nio.file.Path;

public record CliOptions(
        Path inputJar,
        Path outputJson,
        boolean help
) {

    public static CliOptions parse(String[] args) {
        if (args.length == 1 && args[0].equals("--help")) {
            return new CliOptions(null, null, true);
        }

        if (args.length == 0) {
            throw new IllegalArgumentException("Input JAR path is required");
        }

        if (args[0].isBlank() || args[0].startsWith("-")) {
            throw new IllegalArgumentException("The first argument must be an input JAR path");
        }

        if (args.length > 1) {
            if (!args[1].equals("--output")) {
                throw new IllegalArgumentException("Unknown option: " + args[1]);
            }

            if (args.length < 3 || args[2].isBlank() || args[2].startsWith("--")) {
                throw new IllegalArgumentException("--output requires a file path");
            }

            if (args.length > 3) {
                throw new IllegalArgumentException("Too many arguments");
            }
        }

        Path inputJar = Path.of(args[0]);

        if (inputJar.getFileName() == null) {
            throw new IllegalArgumentException("Input path must specify a JAR file");
        }

        String fileName = inputJar.getFileName().toString();
        int extension = fileName.lastIndexOf('.');
        String baseName = extension > 0 ? fileName.substring(0, extension) : fileName;

        Path outputJson = args.length == 3 ? Path.of(args[2]) : Path.of(baseName + "-report.json");

        return new CliOptions(inputJar, outputJson, false);
    }

    public static String usage() {
        return """
                Usage:
                  bytecode-template <input.jar> [--output <report.json>]
                  bytecode-template --help

                Options:
                  --output <path>  JSON report destination
                  --help           Show this help
                """;
    }
}
