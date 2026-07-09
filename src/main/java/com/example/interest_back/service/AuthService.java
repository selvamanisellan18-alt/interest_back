package com.example.interest_back.service;

import com.example.interest_back.dto.LoginRequestDto;
import com.example.interest_back.exception.CustomAppException;
import com.example.interest_back.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtUtil jwtUtil;

    public Map<String, String> authenticate(LoginRequestDto dto) {
        // அப்பாவுக்கான லாகின் லாஜிக் (Username & Password)
        if ("sellan".equals(dto.getUsername()) && "Geetha@123".equals(dto.getPassword())) {

            // லாகின் சக்சஸ் ஆனா, ஒரிஜினல் டோக்கன் ஜெனரேட் ஆகுது
            String token = jwtUtil.generateToken("sellan");

            Map<String, String> response = new HashMap<>();
            response.put("token", token);
            response.put("message", "Login Success!");
            return response;
        } else {
            throw new CustomAppException("பயனர் பெயர் அல்லது கடவுச்சொல் தவறானது! / Invalid Username or Password!", HttpStatus.UNAUTHORIZED);
        }
    }
}