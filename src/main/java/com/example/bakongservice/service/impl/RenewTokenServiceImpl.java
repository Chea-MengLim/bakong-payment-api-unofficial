package com.example.bakongservice.service.impl;

import com.example.bakongservice.config.BakongTokenProvider;
import com.example.bakongservice.model.dto.request.RenewTokenRequest;
import com.example.bakongservice.model.dto.response.RenewTokenResponse;
import com.example.bakongservice.service.RenewTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class RenewTokenServiceImpl implements RenewTokenService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final BakongTokenProvider bakongTokenProvider;

    @Value("${bakong.base-url}")
    private String bakongBaseUrl;

    public RenewTokenServiceImpl(BakongTokenProvider bakongTokenProvider) {
        this.bakongTokenProvider = bakongTokenProvider;
    }

    @Override
    public RenewTokenResponse renewToken(RenewTokenRequest request) {
        String url = bakongBaseUrl + "/renew_token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = Map.of("email", request.getEmail());
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<RenewTokenResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                RenewTokenResponse.class
        );

        RenewTokenResponse result = response.getBody();
        if (result != null && result.getData() != null && result.getData().getToken() != null) {
            bakongTokenProvider.updateToken(result.getData().getToken());
        }
        return result;
    }
}
