package com.example.interest_back.service;

import com.example.interest_back.exception.CustomAppException;
import com.example.interest_back.model.Customer;
import com.example.interest_back.model.Loan;
import com.example.interest_back.repository.CustomerRepository;
import com.example.interest_back.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private CustomerRepository customerRepository;

    // புது லோன் உருவாக்குவதற்கான மெத்தட்
    public Loan createLoan(Long customerId, Double principalAmount, Double interestRate, LocalDate startDate) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomAppException("கஸ்டமர் கிடைக்கவில்லை!", HttpStatus.NOT_FOUND));

        // builder()-க்கு பதிலா நேரடியா Object கிரியேட் பண்றோம் (இதுதான் பக்கா)
        Loan loan = new Loan();
        loan.setCustomer(customer);
        loan.setPrincipalAmount(principalAmount);
        loan.setInterestRate(interestRate);
        loan.setStartDate(startDate);
        loan.setStatus("ACTIVE");
        // End date பைசல் பண்ணும்போதுதான் வரும், அதனால அது தேவையில்லை.

        return loanRepository.save(loan);
    }

    // லோனை பைசல் (Close) செய்வதற்கான மெத்தட்
    public Loan closeLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new CustomAppException("கடன் கணக்கு கிடைக்கவில்லை!", HttpStatus.NOT_FOUND));

        loan.setStatus("CLOSED");
        loan.setEndDate(LocalDate.now()); // எந்த தேதில பைசல் பண்றாங்களோ அந்த தேதி
        return loanRepository.save(loan);
    }
}