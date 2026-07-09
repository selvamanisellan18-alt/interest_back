package com.example.interest_back.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String customerCode; // CUST-123456 மாடல்

    @Column(nullable = false)
    private String name;

    private String fatherName;

    @Column(nullable = false)
    private String phone;

    private String aadharNumber;
    private String address;

    @Column(nullable = false)
    private String village; // எந்த ஊரு

    private String status; // ACTIVE, INACTIVE

    @CreationTimestamp
    private Date createdAt;

    // ஒரு கஸ்டமருக்கு நிறைய லோன் இருக்கலாம்
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Loan> loans;
}