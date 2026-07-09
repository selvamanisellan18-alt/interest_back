package com.example.interest_back.repository;

import com.example.interest_back.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    // ஒரு கஸ்டமரோட மொத்த லோனையும் லிஸ்ட் பண்ண
    List<Loan> findByCustomerId(Long customerId);

    // 🔴 புதுசா ஆட் பண்ணது: Status-ஐ (ACTIVE/CLOSED) வெச்சு லோனை தேடி எடுக்க
    List<Loan> findByStatus(String status);
}