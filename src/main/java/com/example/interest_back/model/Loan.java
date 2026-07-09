package com.example.interest_back.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private Double principalAmount; // வாங்கிய அசல்

    @Column(nullable = false)
    private Double interestRate; // வட்டி (உதாரணம்: 100 ரூபாய்க்கு 1.50 பைசா)

    @Column(nullable = false)
    private LocalDate startDate; // பணம் கொடுத்த தேதி

    // இது லோன் கொடுக்கும்போது காலியாகத்தான் இருக்கும். பைசல் பண்ணும்போது மட்டும் தான் தேதி விழும்.
    @Column(nullable = true)
    private LocalDate endDate;

    // லோன் இப்போ ஓடிக்கிட்டு இருக்கா (ACTIVE) அல்லது பைசல் ஆகிடுச்சா (CLOSED)
    @Column(nullable = false)
    private String status = "ACTIVE";

    @Column(nullable = true)
    private String documentNumber; // பத்திரம் / செக் எண்

    @Column(nullable = true, length = 1000)
    private String remarks; // குறிப்பு

    @Column(nullable = true)
    private LocalDate expectedEndDate; // எதிர்பார்க்கும் முடிவுத் தேதி

    @Column(nullable = true)
    private String documentUrl; // பதிவேற்றப்பட்ட PDF/படம் பத்திரம் கோப்பு பாதை
}