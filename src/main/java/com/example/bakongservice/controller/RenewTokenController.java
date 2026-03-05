package com.example.bakongservice.controller;

import com.example.bakongservice.model.dto.request.RenewTokenRequest;
import com.example.bakongservice.model.dto.response.RenewTokenResponse;
import com.example.bakongservice.service.RenewTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1")
public class RenewTokenController {

    private final RenewTokenService renewTokenService;

    @PostMapping("/renew_token")
    public ResponseEntity<RenewTokenResponse> renewToken(@Valid @RequestBody RenewTokenRequest request) {
        RenewTokenResponse response = renewTokenService.renewToken(request);
        return ResponseEntity.ok(response);
    }
}
