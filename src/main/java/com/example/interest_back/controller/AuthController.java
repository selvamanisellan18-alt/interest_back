package com.example.interest_back.controller;

import com.example.interest_back.dto.LoginRequestDto;
import com.example.interest_back.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // 1. லாகின் பண்ற API
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequestDto loginRequest) {
        Map<String, String> response = authService.authenticate(loginRequest);
        return ResponseEntity.ok(response);
    }

    // 2. லாக்அவுட் பண்ற API (புதுசா ஆட் பண்ணது)
    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        // குறிப்பு: JWT-ல் பேக்கெண்டை விட ஃபிரண்ட்-எண்ட்ல டோக்கனை அழிப்பது தான் உண்மையான லாக்அவுட்.
        // இருந்தாலும் செக்யூரிட்டி Audit-க்காக இந்த API-ஐ வெச்சிருக்கோம்.
        return ResponseEntity.ok("Logout Success! அப்பா கணக்கிலிருந்து வெளியேறிவிட்டார்.");
    }
}