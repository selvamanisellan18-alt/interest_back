package com.example.interest_back.service;

import com.example.interest_back.dto.VattiCalculateDto;
import com.example.interest_back.util.DateMathUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Service
public class CalculatorService {

    public Map<String, Object> calculateManualInterest(VattiCalculateDto dto) {
        int months = DateMathUtils.calculateMonthsBetween(dto.getStartDate(), dto.getEndDate());

        // அசல் * வட்டி * மாசம் / 100
        BigDecimal interestPerMonth = dto.getPrincipalAmount().multiply(dto.getInterestRatePaisa())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        BigDecimal totalInterest = interestPerMonth.multiply(new BigDecimal(months));
        BigDecimal totalAmount = dto.getPrincipalAmount().add(totalInterest);

        Map<String, Object> result = new HashMap<>();
        result.put("monthsCalculated", months);
        result.put("interestPerMonth", interestPerMonth);
        result.put("totalInterest", totalInterest);
        result.put("totalAmountToPay", totalAmount);

        return result;
    }
}