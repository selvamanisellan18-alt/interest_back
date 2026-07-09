package com.example.interest_back.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ownerName; // அப்பா பேரு
    private String shopName; // கடை பேரு
    private String phone;
    private String address;

    private String profileImageUrl; // அப்பா போட்டோ லிங்க்
    private String signatureImageUrl; // சைன் போட்டோ லிங்க்
}