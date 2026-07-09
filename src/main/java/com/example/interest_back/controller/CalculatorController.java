package com.example.interest_back.controller;

import com.example.interest_back.dto.VattiCalculateDto;
import com.example.interest_back.service.CalculatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/calculator")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*")
public class CalculatorController {

    private final CalculatorService calculatorService;

    @PostMapping("/calculate")
    public ResponseEntity<Map<String, Object>> calculateVatti(@RequestBody VattiCalculateDto calculateDto) {
        return ResponseEntity.ok(calculatorService.calculateManualInterest(calculateDto));
    }
}