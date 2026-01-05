package com.example.jsonreader.service;

import com.example.jsonreader.model.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

/**
 * Service class for parsing JSON data using Gson library.
 * This class provides methods to convert JSON strings to Java objects.
 */
public class JsonParser {

    private final Gson gson;

    /**
     * Constructor initializes Gson with pretty printing enabled.
     */
    public JsonParser() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()  // Makes JSON output more readable
                .create();
    }

    /**
     * Parses a JSON string into a list of User objects.
     *
     * @param jsonString The JSON string to parse
     * @return List of User objects
     */
    public List<User> parseUsers(String jsonString) {
        // Define the type for a list of users
        Type userListType = new TypeToken<List<User>>() {}.getType();

        // Parse and return the list
        return gson.fromJson(jsonString, userListType);
    }

    /**
     * Converts a list of User objects back to a formatted JSON string.
     *
     * @param users List of User objects
     * @return Formatted JSON string
     */
    public String toJson(List<User> users) {
        return gson.toJson(users);
    }

    /**
     * Converts a single User object to a JSON string.
     *
     * @param user User object
     * @return JSON string
     */
    public String userToJson(User user) {
        return gson.toJson(user);
    }
}
