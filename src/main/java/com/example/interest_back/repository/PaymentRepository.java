package com.example.interest_back.repository;

import com.example.interest_back.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByLoanId(Long loanId); // ஒரு லோனுக்கு இதுவரைக்கும் கட்டுன வட்டி லிஸ்ட்
}