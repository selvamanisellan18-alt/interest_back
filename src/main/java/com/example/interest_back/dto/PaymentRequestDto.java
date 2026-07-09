package com.example.interest_back.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequestDto {
    private Long loanId;              // எந்த லோனுக்கு பணம் கட்டுறாங்க?
    private Date paymentDate;         // கட்டுன தேதி
    private BigDecimal principalPaid; // அசல் கொடுத்தா அந்த அமௌன்ட்
    private BigDecimal interestPaid;  // வட்டி கொடுத்தா அந்த அமௌன்ட்
    private String paymentType;       // INTEREST_ONLY, PRINCIPAL_ONLY, BOTH
    private String remarks;
}