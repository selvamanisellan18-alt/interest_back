package com.example.interest_back.controller;

import com.example.interest_back.model.Customer;
import com.example.interest_back.model.Loan;
import com.example.interest_back.model.Payment;
import com.example.interest_back.repository.CustomerRepository;
import com.example.interest_back.repository.LoanRepository;
import com.example.interest_back.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*")
public class LoanController {

    private final LoanRepository loanRepository;
    private final CustomerRepository customerRepository;
    private final PaymentRepository paymentRepository;

    // 1. புது லோன் உருவாக்குவதற்கான API (ஆவணப் பதிவேற்றம் மற்றும் கூடுதல் விவரங்களுடன்)
    @PostMapping("/create")
    public ResponseEntity<?> createLoan(
            @RequestParam("customerId") Long customerId,
            @RequestParam("principalAmount") Double principalAmount,
            @RequestParam("interestRate") Double interestRate,
            @RequestParam("startDate") String startDate,
            @RequestParam(value = "expectedEndDate", required = false) String expectedEndDate,
            @RequestParam(value = "documentNumber", required = false) String documentNumber,
            @RequestParam(value = "remarks", required = false) String remarks,
            @RequestParam(value = "document", required = false) org.springframework.web.multipart.MultipartFile document) throws java.io.IOException {

        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("கஸ்டமர் இல்லை!");
        }

        Loan newLoan = new Loan();
        newLoan.setCustomer(customerOpt.get());
        newLoan.setPrincipalAmount(principalAmount);
        newLoan.setInterestRate(interestRate);
        newLoan.setStartDate(LocalDate.parse(startDate));
        newLoan.setStatus("ACTIVE");

        if (expectedEndDate != null && !expectedEndDate.trim().isEmpty()) {
            newLoan.setExpectedEndDate(LocalDate.parse(expectedEndDate));
        }
        if (documentNumber != null && !documentNumber.trim().isEmpty()) {
            newLoan.setDocumentNumber(documentNumber.trim());
        }
        if (remarks != null && !remarks.trim().isEmpty()) {
            newLoan.setRemarks(remarks.trim());
        }

        // கோப்பு பதிவேற்ற லாஜிக் (File Upload)
        if (document != null && !document.isEmpty()) {
            String uploadDir = "uploads/";
            java.nio.file.Path uploadPath = java.nio.file.Paths.get(uploadDir);
            if (!java.nio.file.Files.exists(uploadPath)) {
                java.nio.file.Files.createDirectories(uploadPath);
            }
            String fileName = "doc_" + System.currentTimeMillis() + "_" + document.getOriginalFilename();
            java.nio.file.Files.copy(document.getInputStream(), uploadPath.resolve(fileName), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            newLoan.setDocumentUrl("/uploads/" + fileName);
        }

        Loan savedLoan = loanRepository.save(newLoan);
        return ResponseEntity.ok(savedLoan);
    }

    // 2. Active லோன்கள் மற்றும் Pending வட்டி கணக்கிடும் API (மாஸ் லாஜிக் 🔥)
    @GetMapping("/active-list")
    public ResponseEntity<?> getActiveLoansWithPending() {
        List<Loan> activeLoans = loanRepository.findByStatus("ACTIVE");
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (Loan loan : activeLoans) {
            Map<String, Object> map = new HashMap<>();
            map.put("loanId", loan.getId());
            map.put("customerName", loan.getCustomer().getName());
            map.put("principalAmount", loan.getPrincipalAmount());
            map.put("interestRate", loan.getInterestRate());
            map.put("startDate", loan.getStartDate());
            map.put("expectedEndDate", loan.getExpectedEndDate());
            map.put("documentNumber", loan.getDocumentNumber());
            map.put("remarks", loan.getRemarks());
            map.put("documentUrl", loan.getDocumentUrl());

            // லாஜிக்: கடைசியா எப்ப வட்டி கட்டுனாருனு தேடுறோம்
            List<Payment> payments = paymentRepository.findByLoanId(loan.getId());
            LocalDate lastPaidDate = loan.getStartDate(); // ஆரம்பத்துல லோன் வாங்குன தேதி

            for (Payment p : payments) {
                // கடைசியா கட்டுன "INTEREST" தேதியை மட்டும் அப்டேட் பண்றோம்
                if ("INTEREST".equalsIgnoreCase(p.getPaymentType()) && p.getPaymentDate().isAfter(lastPaidDate)) {
                    lastPaidDate = p.getPaymentDate();
                }
            }

            // இன்னைக்கு தேதி வரைக்கும் எத்தனை மாசம் பெண்டிங் இருக்குனு கண்டுபிடிக்கிறோம்
            long pendingMonths = ChronoUnit.MONTHS.between(lastPaidDate, LocalDate.now());
            if (pendingMonths < 0) pendingMonths = 0;

            // பெண்டிங் வட்டி எவ்வளவுனு கால்குலேட் பண்றோம் (அசல் * (வட்டி/100) * மாசம்)
            double pendingAmount = loan.getPrincipalAmount() * (loan.getInterestRate() / 100) * pendingMonths;

            map.put("lastPaidDate", lastPaidDate);
            map.put("pendingMonths", pendingMonths); // பெண்டிங் மாதங்கள்
            map.put("pendingInterestAmount", pendingAmount); // பெண்டிங் வட்டி பணம்

            responseList.add(map);
        }
        return ResponseEntity.ok(responseList);
    }

    // 3. பைசல் ஆன லோன்கள் (History & Remarks) API
    @GetMapping("/history-list")
    public ResponseEntity<?> getHistoryLoans() {
        List<Loan> closedLoans = loanRepository.findByStatus("CLOSED");
        List<Map<String, Object>> responseList = new ArrayList<>();

        for(Loan loan : closedLoans) {
            Map<String, Object> map = new HashMap<>();
            map.put("loanId", loan.getId());
            map.put("customerName", loan.getCustomer().getName());
            map.put("principalAmount", loan.getPrincipalAmount());
            map.put("startDate", loan.getStartDate());
            map.put("endDate", loan.getEndDate());
            map.put("expectedEndDate", loan.getExpectedEndDate());
            map.put("documentNumber", loan.getDocumentNumber());
            map.put("remarks", loan.getRemarks() != null ? loan.getRemarks() : "கணக்கு பைசல் செய்யப்பட்டது (Settled Cleanly)");
            map.put("documentUrl", loan.getDocumentUrl());

            responseList.add(map);
        }
        return ResponseEntity.ok(responseList);
    }
}