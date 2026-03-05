package com.example.bakongservice.config;

/**
 * Provides the Bakong API token, typically from bakong_api_token.json.
 * Supports updating the token in memory and persisting to file when renewed.
 */
public interface BakongTokenProvider {

    String getToken();

    /**
     * Updates the token (e.g. after renew) and persists to the token file when using a writable path.
     */
    void updateToken(String token);
}
