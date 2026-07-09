package com.example.interest_back.service;

import com.example.interest_back.model.Payment;
import com.example.interest_back.model.Loan;
import com.example.interest_back.model.Profile;
import com.example.interest_back.exception.CustomAppException;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.File;

@Service
@RequiredArgsConstructor
public class ReceiptPdfService {

    private final ProfileService profileService;

    // LoanId-க்கு பதிலா Payment ஆப்ஜெக்ட்டை உள்ளே வாங்குறோம் (அப்பதான் கட்டின காசு எவ்ளோனு தெரியும்)
    public byte[] generateReceipt(Payment payment) {
        Loan loan = payment.getLoan();

        Profile profile = profileService.getProfile();
        String shopName = (profile != null && profile.getShopName() != null) ? profile.getShopName() : "Sellan Finance";

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A5);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Paragraph title = new Paragraph(shopName, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph("--------------------------------------------------"));

            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);

            document.add(new Paragraph("Customer: " + loan.getCustomer().getName(), normalFont));
            document.add(new Paragraph("Principal (அசல்): Rs. " + loan.getPrincipalAmount(), normalFont));
            document.add(new Paragraph("Interest Rate: " + loan.getInterestRate() + " Paisa", normalFont));

            // பைசல் பண்ண விவரங்கள்
            document.add(new Paragraph("Paid Amount (செலுத்திய தொகை): Rs. " + payment.getAmountPaid(), boldFont));
            document.add(new Paragraph("Payment Date: " + payment.getPaymentDate().toString(), normalFont));
            document.add(new Paragraph("Status: ACCOUNT CLOSED (கணக்கு பைசல் செய்யப்பட்டது)", boldFont));

            document.add(new Paragraph("--------------------------------------------------"));

            // உங்களோட பழைய Signature லாஜிக் அப்படியே இருக்கு!
            if (profile != null && profile.getSignatureImageUrl() != null) {
                try {
                    String imagePath = System.getProperty("user.dir") + profile.getSignatureImageUrl().replace("/", File.separator);
                    Image signImage = Image.getInstance(imagePath);
                    signImage.scaleToFit(100, 50);
                    signImage.setAlignment(Element.ALIGN_RIGHT);
                    document.add(new Paragraph("\nAuthorized Signature:\n"));
                    document.add(signImage);
                } catch (Exception e) {
                    document.add(new Paragraph("\nAuth Sign: " + profile.getOwnerName()));
                }
            } else {
                document.add(new Paragraph("\nAuth Sign: " + shopName));
            }

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new CustomAppException("PDF ஜெனரேட் பண்ண முடியல: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}