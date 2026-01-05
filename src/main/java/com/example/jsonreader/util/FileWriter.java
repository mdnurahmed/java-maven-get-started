package com.example.jsonreader.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility class for writing data to files.
 * This class provides methods to write strings to files with various options.
 */
public class FileWriter {

    private final String outputDirectory;

    /**
     * Constructor that sets the output directory.
     *
     * @param outputDirectory The directory where files will be written
     */
    public FileWriter(String outputDirectory) {
        this.outputDirectory = outputDirectory;
        createDirectoryIfNotExists();
    }

    /**
     * Creates the output directory if it doesn't exist.
     */
    private void createDirectoryIfNotExists() {
        File directory = new File(outputDirectory);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }

    /**
     * Writes content to a file with a timestamped filename.
     *
     * @param content The content to write
     * @param filePrefix The prefix for the filename (e.g., "users")
     * @return The path to the created file
     * @throws IOException if writing fails
     */
    public String writeWithTimestamp(String content, String filePrefix) throws IOException {
        // Generate timestamp
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = filePrefix + "_" + timestamp + ".json";

        return writeToFile(content, filename);
    }

    /**
     * Writes content to a specific file.
     *
     * @param content The content to write
     * @param filename The name of the file
     * @return The path to the created file
     * @throws IOException if writing fails
     */
    public String writeToFile(String content, String filename) throws IOException {
        Path filePath = Paths.get(outputDirectory, filename);

        // Write content to file using BufferedWriter for efficiency
        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            writer.write(content);
        }

        return filePath.toAbsolutePath().toString();
    }

    /**
     * Appends content to an existing file.
     *
     * @param content The content to append
     * @param filename The name of the file
     * @return The path to the file
     * @throws IOException if appending fails
     */
    public String appendToFile(String content, String filename) throws IOException {
        Path filePath = Paths.get(outputDirectory, filename);

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            writer.write(content);
            writer.newLine();
        }

        return filePath.toAbsolutePath().toString();
    }

    /**
     * Gets the output directory path.
     *
     * @return The output directory path
     */
    public String getOutputDirectory() {
        return outputDirectory;
    }
}
