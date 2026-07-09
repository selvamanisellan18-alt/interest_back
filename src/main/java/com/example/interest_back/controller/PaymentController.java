package com.example.interest_back.controller;

import com.example.interest_back.model.Loan;
import com.example.interest_back.model.Payment;
import com.example.interest_back.repository.LoanRepository;
import com.example.interest_back.repository.PaymentRepository;
import com.example.interest_back.service.ReceiptPdfService; // 🔴 மாத்தப்பட்ட இடம்
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(originPatterns = "*")
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private ReceiptPdfService receiptPdfService; // 🔴 மாத்தப்பட்ட இடம்

    // பணம் கட்டுறதுக்கான மெயின் API
    @PostMapping("/pay")
    public ResponseEntity<?> makePayment(@RequestParam Long loanId,
                                         @RequestParam Double amount,
                                         @RequestParam String date,
                                         @RequestParam String type) { // type = "INTEREST" or "SETTLEMENT"

        Optional<Loan> loanOpt = loanRepository.findById(loanId);
        if (loanOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("லோன் விவரம் கிடைக்கவில்லை!");
        }

        Loan loan = loanOpt.get();
        Payment payment = new Payment();
        payment.setLoan(loan);
        payment.setAmountPaid(amount);
        payment.setPaymentDate(LocalDate.parse(date));
        payment.setPaymentType(type);


        if (type.equalsIgnoreCase("INTEREST")) {
            paymentRepository.save(payment);
            return ResponseEntity.ok("வட்டி வரவு வைக்கப்பட்டது. அசல் அப்படியே தொடர்கிறது!");
        }


        else if (type.equalsIgnoreCase("SETTLEMENT")) {
            loan.setEndDate(LocalDate.parse(date));
            loan.setStatus("CLOSED");
            loanRepository.save(loan); // லோனை க்ளோஸ் பண்றோம்

            Payment savedPayment = paymentRepository.save(payment);


            byte[] pdfBytes = receiptPdfService.generateReceipt(savedPayment);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=receipt_" + loan.getId() + ".pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdfBytes);
        }

        return ResponseEntity.badRequest().body("தவறான Payment Type!");
    }

    // JSON payload-ஐ கொண்டு பணம் செலுத்துவதற்கான புதிய API
    @PostMapping
    public ResponseEntity<?> createPaymentJson(@RequestBody com.example.interest_back.dto.PaymentRequestDto requestDto) {
        Optional<Loan> loanOpt = loanRepository.findById(requestDto.getLoanId());
        if (loanOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("லோன் விவரம் கிடைக்கவில்லை!");
        }
        Loan loan = loanOpt.get();

        Payment payment = new Payment();
        payment.setLoan(loan);
        payment.setPaymentDate(requestDto.getPaymentDate() != null ? 
            new java.sql.Date(requestDto.getPaymentDate().getTime()).toLocalDate() : LocalDate.now());
        
        double principalPaid = requestDto.getPrincipalPaid() != null ? requestDto.getPrincipalPaid().doubleValue() : 0.0;
        double interestPaid = requestDto.getInterestPaid() != null ? requestDto.getInterestPaid().doubleValue() : 0.0;
        
        payment.setPrincipalPaid(principalPaid);
        payment.setInterestPaid(interestPaid);
        payment.setAmountPaid(principalPaid + interestPaid);
        payment.setPaymentType(requestDto.getPaymentType());
        payment.setRemarks(requestDto.getRemarks());

        // அசல் கட்டியிருந்தால் அசல் தொகையை கழிக்கவும்
        if (principalPaid > 0) {
            double remainingPrincipal = loan.getPrincipalAmount() - principalPaid;
            if (remainingPrincipal < 0) remainingPrincipal = 0.0;
            loan.setPrincipalAmount(remainingPrincipal);
        }

        // கணக்கை முழுமையாக முடித்தால் அல்லது அசல் 0 ஆகிவிட்டால்
        if ("SETTLEMENT".equalsIgnoreCase(requestDto.getPaymentType()) || loan.getPrincipalAmount() <= 0) {
            loan.setEndDate(payment.getPaymentDate());
            loan.setStatus("CLOSED");
        }
        
        loanRepository.save(loan);
        Payment savedPayment = paymentRepository.save(payment);
        
        com.example.interest_back.dto.PaymentResponseDto responseDto = com.example.interest_back.dto.PaymentResponseDto.builder()
                .id(savedPayment.getId())
                .loanId(loan.getId())
                .paymentDate(java.sql.Date.valueOf(savedPayment.getPaymentDate()))
                .principalPaid(java.math.BigDecimal.valueOf(principalPaid))
                .interestPaid(java.math.BigDecimal.valueOf(interestPaid))
                .paymentType(savedPayment.getPaymentType())
                .remarks(savedPayment.getRemarks())
                .createdAt(new java.util.Date())
                .build();

        return ResponseEntity.ok(responseDto);
    }
}