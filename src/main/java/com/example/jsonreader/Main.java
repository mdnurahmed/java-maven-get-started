package com.example.jsonreader;

import com.example.jsonreader.model.User;
import com.example.jsonreader.service.ApiService;
import com.example.jsonreader.service.JsonParser;
import com.example.jsonreader.util.FileWriter;

import java.io.IOException;
import java.util.List;

/**
 * Main application class that orchestrates the entire workflow:
 * 1. Fetches JSON data from an API
 * 2. Parses the JSON into Java objects
 * 3. Writes the data to a file
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== JSON Reader Application ===");
        System.out.println("Starting application...\n");

        // Initialize services and utilities
        ApiService apiService = new ApiService();
        JsonParser jsonParser = new JsonParser();
        FileWriter fileWriter = new FileWriter("output");

        try {
            // Step 1: Fetch data from API
            System.out.println("[1/4] Fetching data from API...");
            String jsonResponse = apiService.fetchUsers();
            System.out.println("Successfully fetched data from: https://jsonplaceholder.typicode.com/users");
            System.out.println("Response size: " + jsonResponse.length() + " characters\n");

            // Step 2: Parse JSON to Java objects
            System.out.println("[2/4] Parsing JSON data...");
            List<User> users = jsonParser.parseUsers(jsonResponse);
            System.out.println("Successfully parsed " + users.size() + " users\n");

            // Step 3: Display some information
            System.out.println("[3/4] Sample data from first user:");
            if (!users.isEmpty()) {
                User firstUser = users.get(0);
                System.out.println("  - Name: " + firstUser.getName());
                System.out.println("  - Email: " + firstUser.getEmail());
                System.out.println("  - City: " + firstUser.getAddress().getCity());
                System.out.println("  - Company: " + firstUser.getCompany().getName());
            }
            System.out.println();

            // Step 4: Write to file
            System.out.println("[4/4] Writing data to file...");
            String formattedJson = jsonParser.toJson(users);
            String filePath = fileWriter.writeWithTimestamp(formattedJson, "users");
            System.out.println("Successfully wrote data to: " + filePath);

            // Also create a summary file
            String summaryPath = createSummaryFile(users, fileWriter);
            System.out.println("Created summary file: " + summaryPath);

            System.out.println("\n=== Application completed successfully! ===");

        } catch (IOException e) {
            System.err.println("Error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Clean up resources
            apiService.close();
        }
    }

    /**
     * Creates a summary text file with user information.
     *
     * @param users List of users
     * @param fileWriter FileWriter instance
     * @return Path to the summary file
     * @throws IOException if writing fails
     */
    private static String createSummaryFile(List<User> users, FileWriter fileWriter) throws IOException {
        StringBuilder summary = new StringBuilder();
        summary.append("USER SUMMARY REPORT\n");
        summary.append("===================\n\n");
        summary.append("Total Users: ").append(users.size()).append("\n\n");

        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            summary.append((i + 1)).append(". ").append(user.getName()).append("\n");
            summary.append("   Email: ").append(user.getEmail()).append("\n");
            summary.append("   Phone: ").append(user.getPhone()).append("\n");
            summary.append("   City: ").append(user.getAddress().getCity()).append("\n");
            summary.append("   Company: ").append(user.getCompany().getName()).append("\n");
            summary.append("\n");
        }

        return fileWriter.writeToFile(summary.toString(), "users_summary.txt");
    }
}
