package com.example.bakongservice.controller;

import com.example.bakongservice.model.dto.request.CheckBakongAccountRequest;
import com.example.bakongservice.model.dto.response.CheckBakongAccountResponse;
import com.example.bakongservice.service.CheckBakongAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1")
public class CheckBakongAccountController {

    private final CheckBakongAccountService checkBakongAccountService;

    @PostMapping("/check_bakong_account")
    public ResponseEntity<CheckBakongAccountResponse> checkBakongAccount(
            @Valid @RequestBody CheckBakongAccountRequest request) {
        CheckBakongAccountResponse response = checkBakongAccountService.checkBakongAccount(request);
        return ResponseEntity.ok(response);
    }
}
