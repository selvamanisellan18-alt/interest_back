package com.example.interest_back.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanRequestDto {
    private Long customerId;          // எந்த கஸ்டமருக்கு லோன்?
    private BigDecimal principalAmount; // எவ்வளவு பணம்?
    private BigDecimal interestRatePaisa; // வட்டி எத்தனை பைசா?
    private Date startDate;           // ஆரம்ப தேதி
    private Date expectedEndDate;     // முடியுற தேதி
    private String documentNumber;    // பத்திரம் நம்பர்
    private String remarks;           // குறிப்பு
}