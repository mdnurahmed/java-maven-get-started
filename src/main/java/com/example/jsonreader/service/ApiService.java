package com.example.jsonreader.service;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Service class for making HTTP requests to external APIs.
 * This class uses OkHttp library to perform HTTP operations.
 */
public class ApiService {

    private final OkHttpClient client;
    private static final String BASE_URL = "https://jsonplaceholder.typicode.com";

    /**
     * Constructor initializes the OkHttpClient with custom timeouts.
     */
    public ApiService() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Fetches users data from the JSONPlaceholder API.
     *
     * @return JSON string containing the users data
     * @throws IOException if the request fails
     */
    public String fetchUsers() throws IOException {
        String url = BASE_URL + "/users";
        return makeGetRequest(url);
    }

    /**
     * Makes a GET request to the specified URL.
     *
     * @param url The URL to make the request to
     * @return Response body as a string
     * @throws IOException if the request fails
     */
    private String makeGetRequest(String url) throws IOException {
        // Build the request
        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("Accept", "application/json")
                .build();

        // Execute the request and get the response
        try (Response response = client.newCall(request).execute()) {
            // Check if the request was successful
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected response code: " + response.code());
            }

            // Get the response body
            if (response.body() != null) {
                return response.body().string();
            } else {
                throw new IOException("Response body is null");
            }
        }
    }

    /**
     * Closes the HTTP client and releases resources.
     */
    public void close() {
        if (client != null) {
            client.dispatcher().executorService().shutdown();
            client.connectionPool().evictAll();
        }
    }
}
