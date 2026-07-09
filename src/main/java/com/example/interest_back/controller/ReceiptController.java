package com.example.interest_back.controller;

import com.example.interest_back.model.Payment;
import com.example.interest_back.repository.PaymentRepository;
import com.example.interest_back.service.ReceiptPdfService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/receipts")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*")
public class ReceiptController {

    private final ReceiptPdfService receiptPdfService;
    private final PaymentRepository paymentRepository; // டேட்டாபேஸ்ல தேட இது வேணும்!

    @GetMapping("/generate/{loanId}")
    public ResponseEntity<?> generateReceipt(@PathVariable Long loanId) {

        // 1. இந்த லோனுக்கு கட்டிய எல்லா பேமெண்ட்டையும் டேட்டாபேஸ்ல இருந்து எடுக்கிறோம்
        List<Payment> payments = paymentRepository.findByLoanId(loanId);

        // 2. அதுல "SETTLEMENT" (பைசல்) பண்ணுன பேமெண்ட்டை மட்டும் தேடி எடுக்கிறோம்
        Payment settlementPayment = payments.stream()
                .filter(p -> "SETTLEMENT".equalsIgnoreCase(p.getPaymentType()))
                .findFirst()
                .orElse(null);

        // 3. பைசல் பேமெண்ட் இல்லைனா எரர் மெசேஜ் அனுப்புறோம்
        if (settlementPayment == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("இந்த லோன் இன்னும் பைசல் செய்யப்படவில்லை! ரசீது கிடைக்கவில்லை.");
        }

        // 4. செட்டில்மெண்ட் ஆப்ஜெக்ட்டை சர்வீஸ்-க்கு அனுப்பி PDF ரெடி பண்றோம் (இதுதான் எரரை பிக்ஸ் பண்ணும்)
        byte[] pdfBytes = receiptPdfService.generateReceipt(settlementPayment);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "receipt_" + loanId + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
}