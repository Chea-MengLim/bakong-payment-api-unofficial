package com.example.bakongservice.service.impl;

import com.example.bakongservice.config.BakongTokenProvider;
import com.example.bakongservice.model.dto.request.CheckBakongAccountRequest;
import com.example.bakongservice.model.dto.response.CheckBakongAccountResponse;
import com.example.bakongservice.service.CheckBakongAccountService;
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
public class CheckBakongAccountServiceImpl implements CheckBakongAccountService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final BakongTokenProvider bakongTokenProvider;

    @Value("${bakong.base-url}")
    private String bakongBaseUrl;

    public CheckBakongAccountServiceImpl(BakongTokenProvider bakongTokenProvider) {
        this.bakongTokenProvider = bakongTokenProvider;
    }

    @Override
    public CheckBakongAccountResponse checkBakongAccount(CheckBakongAccountRequest request) {
        String url = bakongBaseUrl + "/check_bakong_account";

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(bakongTokenProvider.getToken());
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> body = Map.of("accountId", request.getAccountId());
        HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<CheckBakongAccountResponse> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                CheckBakongAccountResponse.class
        );

        return response.getBody();
    }
}
