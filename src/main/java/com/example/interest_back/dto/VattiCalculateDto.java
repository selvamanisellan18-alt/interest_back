package com.example.interest_back.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VattiCalculateDto {
    private BigDecimal principalAmount; // அசல்
    private BigDecimal interestRatePaisa; // வட்டி
    private LocalDate startDate; // வாங்குன தேதி
    private LocalDate endDate; // கணக்கு பாக்குற தேதி
}