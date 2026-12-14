package com.example;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsersApiTest {
    private static final URI USERS_ENDPOINT = URI.create("https://gorest.co.in/public/v2/users");

    @Test
    void getUsersReturnsSuccessfulJsonResponse() throws IOException, InterruptedException {
        String token = System.getenv("GOREST_TOKEN");
        assertTrue(token != null && !token.isBlank(),
                "Set the GOREST_TOKEN environment variable before running this API test");

        HttpRequest request = HttpRequest.newBuilder(USERS_ENDPOINT)
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode(), "GET /public/v2/users should succeed");
        assertTrue(response.headers()
                        .firstValue("Content-Type")
                        .orElse("")
                        .contains("application/json"),
                "The response should be JSON");
    }
}
