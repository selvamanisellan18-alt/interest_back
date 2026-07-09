package com.example.interest_back.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDto {
    private Long id;
    private Long loanId;
    private Date paymentDate;
    private BigDecimal principalPaid;
    private BigDecimal interestPaid;
    private String paymentType;
    private String remarks;
    private Date createdAt;
}