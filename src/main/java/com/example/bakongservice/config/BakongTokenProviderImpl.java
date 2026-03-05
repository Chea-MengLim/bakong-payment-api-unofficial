package com.example.bakongservice.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class BakongTokenProviderImpl implements BakongTokenProvider {

    private static final String DEFAULT_CLASSPATH_TOKEN = "static/bakong_api_token.json";
    private static final String DEFAULT_FILE_TOKEN = "bakong_api_token.json";

    private final AtomicReference<String> tokenCache = new AtomicReference<>();
    private final Path writableTokenPath;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public BakongTokenProviderImpl() {
        this.writableTokenPath = Paths.get(DEFAULT_FILE_TOKEN).toAbsolutePath();
    }

    @Override
    public String getToken() {
        String cached = tokenCache.get();
        if (cached != null && !cached.isBlank()) {
            return cached;
        }
        String loaded = loadTokenFromFile();
        if (loaded != null) {
            tokenCache.set(loaded);
            return loaded;
        }
        loaded = loadTokenFromClasspath();
        if (loaded != null) {
            tokenCache.set(loaded);
            try {
                String json = objectMapper.writeValueAsString(java.util.Map.of("token", loaded));
                Files.writeString(writableTokenPath, json);
            } catch (IOException ignored) {
                // optional: persist classpath token to file for future renews
            }
            return loaded;
        }
        throw new IllegalStateException(
                "Bakong token not found. Place a bakong_api_token.json (with {\"token\":\"...\"}) in the working directory or in classpath:static/");
    }

    @Override
    public void updateToken(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        tokenCache.set(token);
        try {
            String json = objectMapper.writeValueAsString(java.util.Map.of("token", token));
            Files.writeString(writableTokenPath, json);
        } catch (IOException e) {
            throw new IllegalStateException("Could not persist token to " + writableTokenPath, e);
        }
    }

    private String loadTokenFromFile() {
        if (!Files.isRegularFile(writableTokenPath)) {
            return null;
        }
        try {
            String content = Files.readString(writableTokenPath);
            JsonNode root = objectMapper.readTree(content);
            if (root != null && root.has("token")) {
                return root.get("token").asText();
            }
        } catch (IOException ignored) {
            // fall back to classpath
        }
        return null;
    }

    private String loadTokenFromClasspath() {
        Resource resource = new ClassPathResource(DEFAULT_CLASSPATH_TOKEN);
        if (!resource.exists()) {
            return null;
        }
        try (InputStream is = resource.getInputStream()) {
            JsonNode root = objectMapper.readTree(is);
            if (root != null && root.has("token")) {
                return root.get("token").asText();
            }
        } catch (IOException ignored) {
            // fall through
        }
        return null;
    }
}
