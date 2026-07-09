package com.example.interest_back.service;

import com.example.interest_back.model.Profile;
import com.example.interest_back.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final String UPLOAD_DIR = "uploads/";

    public Profile saveOrUpdateProfile(String ownerName, String shopName, String phone, String address,
                                       MultipartFile profileImage, MultipartFile signatureImage) throws IOException {

        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        List<Profile> profiles = profileRepository.findAll();
        Profile profile = profiles.isEmpty() ? new Profile() : profiles.get(0);

        if (ownerName != null) profile.setOwnerName(ownerName);
        if (shopName != null) profile.setShopName(shopName);
        if (phone != null) profile.setPhone(phone);
        if (address != null) profile.setAddress(address);

        if (profileImage != null && !profileImage.isEmpty()) {
            String fileName = "profile_" + System.currentTimeMillis() + "_" + profileImage.getOriginalFilename();
            Files.copy(profileImage.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            profile.setProfileImageUrl("/uploads/" + fileName);
        }

        if (signatureImage != null && !signatureImage.isEmpty()) {
            String fileName = "sign_" + System.currentTimeMillis() + "_" + signatureImage.getOriginalFilename();
            Files.copy(signatureImage.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            profile.setSignatureImageUrl("/uploads/" + fileName);
        }

        return profileRepository.save(profile);
    }

    public Profile getProfile() {
        List<Profile> profiles = profileRepository.findAll();
        return profiles.isEmpty() ? null : profiles.get(0);
    }
}