package com.example.interest_back.util;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DateMathUtils {

    // வட்டி கணக்குக்கு அப்பா யூஸ் பண்ற ஸ்டாண்டர்ட் லாஜிக்
    // "நாட்களை கணக்கிட்டு அதை 30-ஆல் வகுத்து மாசமா மாத்துறது"
    public static int calculateMonthsBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }

        // மொத்தம் எத்தனை நாட்கள்னு கண்டுபிடிக்க
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);

        // ஊர்ல 30 நாள்னா ஒரு மாசம்னு கணக்கு வைப்பாங்க (மாசம் 31 ஆ இருந்தாலும்)
        // ஆனா இந்த மெத்தட் முழு மாசத்தை மட்டும் ரிட்டர்ன் பண்ணும்
        return (int) Math.ceil((double) daysBetween / 30.0);
    }

    // பணம் கட்டின தேதி தப்பா ஃபிச்சியர்ல (Future date) இருக்கானு செக் பண்ண
    public static boolean isFutureDate(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now());
    }
}