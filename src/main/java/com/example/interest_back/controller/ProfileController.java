package com.example.interest_back.controller;

import com.example.interest_back.model.Profile;
import com.example.interest_back.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*")
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/update")
    public ResponseEntity<Profile> updateProfile(
            @RequestParam("ownerName") String ownerName,
            @RequestParam("shopName") String shopName,
            @RequestParam("phone") String phone,
            @RequestParam("address") String address,
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
            @RequestParam(value = "signatureImage", required = false) MultipartFile signatureImage) throws IOException {

        Profile updatedProfile = profileService.saveOrUpdateProfile(ownerName, shopName, phone, address, profileImage, signatureImage);
        return ResponseEntity.ok(updatedProfile);
    }

    @GetMapping
    public ResponseEntity<Profile> getProfile() {
        Profile profile = profileService.getProfile();
        return profile != null ? ResponseEntity.ok(profile) : ResponseEntity.notFound().build();
    }
}