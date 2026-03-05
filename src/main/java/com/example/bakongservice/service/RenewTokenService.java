package com.example.bakongservice.service;

import com.example.bakongservice.model.dto.request.RenewTokenRequest;
import com.example.bakongservice.model.dto.response.RenewTokenResponse;

public interface RenewTokenService {

    RenewTokenResponse renewToken(RenewTokenRequest request);
}
