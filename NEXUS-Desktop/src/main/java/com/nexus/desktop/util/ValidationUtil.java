package com.nexus.desktop.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class ValidationUtil {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isInstitutionalEmail(String email, String allowedDomain) {
        if (!isValidEmail(email)) return false;
        if (allowedDomain == null || allowedDomain.trim().isEmpty()) return true;
        return email.trim().toLowerCase().endsWith("@" + allowedDomain.trim().toLowerCase());
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isValidRollNumber(String rollNumber) {
        return rollNumber != null && !rollNumber.trim().isEmpty() && rollNumber.trim().length() >= 4;
    }

    public static boolean isValidCgpa(String cgpaStr) {
        if (cgpaStr == null || cgpaStr.trim().isEmpty()) return false;
        try {
            BigDecimal cgpa = new BigDecimal(cgpaStr.trim());
            return cgpa.compareTo(BigDecimal.ZERO) >= 0 && cgpa.compareTo(new BigDecimal("10.0")) <= 0;
        } catch (Exception e) {
            return false;
        }
    }
}
