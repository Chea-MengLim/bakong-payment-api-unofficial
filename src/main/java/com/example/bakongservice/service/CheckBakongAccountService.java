package com.example.bakongservice.service;

import com.example.bakongservice.model.dto.request.CheckBakongAccountRequest;
import com.example.bakongservice.model.dto.response.CheckBakongAccountResponse;

public interface CheckBakongAccountService {

    CheckBakongAccountResponse checkBakongAccount(CheckBakongAccountRequest request);
}
