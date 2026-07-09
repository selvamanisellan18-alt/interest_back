package com.example.interest_back.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(nullable = false)
    private Double amountPaid; // எவ்வளவு பணம் கட்டிருக்காங்க

    @Column(nullable = false)
    private LocalDate paymentDate; // கட்டிய தேதி

    // இது வட்டி மட்டும் கட்டுறாரா ("INTEREST") அல்லது பைசல் பண்றாரா ("SETTLEMENT") னு குறிக்க
    @Column(nullable = false)
    private String paymentType;

    @Column(nullable = true)
    private Double principalPaid; // கட்டிய அசல்

    @Column(nullable = true)
    private Double interestPaid; // கட்டிய வட்டி

    @Column(nullable = true, length = 1000)
    private String remarks; // வரவு குறிப்புகள்

    @Column(nullable = false)
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();
}