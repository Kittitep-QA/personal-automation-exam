package com.example;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsersApiTest {
    private static final URI USERS_ENDPOINT = URI.create("https://gorest.co.in/public/v2/users");

    @Test
    void getUsersReturnsSuccessfulJsonResponse() throws IOException, InterruptedException {
        String token = getGoRestToken();
        assertTrue(token != null && !token.isBlank(),
                "Set GOREST_TOKEN in .env or as an environment variable before running this API test");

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

    private static String getGoRestToken() throws IOException {
        String environmentToken = System.getenv("GOREST_TOKEN");
        if (environmentToken != null && !environmentToken.isBlank()) {
            return environmentToken;
        }

        Path directory = Path.of("").toAbsolutePath();
        while (directory != null) {
            Path envFile = directory.resolve(".env");
            if (Files.isRegularFile(envFile)) {
                List<String> lines = Files.readAllLines(envFile, StandardCharsets.UTF_8);
                for (String line : lines) {
                    String entry = line.trim();
                    if (entry.startsWith("GOREST_TOKEN=")) {
                        String token = entry.substring("GOREST_TOKEN=".length()).trim();
                        if (!token.isBlank()) {
                            return token;
                        }
                    }
                }
                break;
            }
            directory = directory.getParent();
        }

        return null;
    }
}
