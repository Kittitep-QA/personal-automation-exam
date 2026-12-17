package config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class GoRestTokenProvider {
    private GoRestTokenProvider() {
    }

    public static String getGoRestToken() throws IOException {
        String environmentToken = System.getenv("GOREST_API_TOKEN");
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
                    if (entry.startsWith("GOREST_API_TOKEN=")) {
                        String token = entry.substring("GOREST_API_TOKEN=".length()).trim();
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
