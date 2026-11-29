package com.nexus.desktop;

import com.nexus.desktop.util.ValidationUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ValidationUtilTest {

    @Test
    public void testEmailValidation() {
        assertTrue(ValidationUtil.isValidEmail("student@nexus.edu"));
        assertTrue(ValidationUtil.isValidEmail("john.doe@thapar.edu"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail("@missingusername.com"));
        assertFalse(ValidationUtil.isValidEmail(null));
    }

    @Test
    public void testInstitutionalDomain() {
        assertTrue(ValidationUtil.isInstitutionalEmail("candidate@nexus.edu", "nexus.edu"));
        assertFalse(ValidationUtil.isInstitutionalEmail("candidate@gmail.com", "nexus.edu"));
        assertTrue(ValidationUtil.isInstitutionalEmail("candidate@gmail.com", null));
    }

    @Test
    public void testPasswordValidation() {
        assertTrue(ValidationUtil.isValidPassword("secret123"));
        assertTrue(ValidationUtil.isValidPassword("123456"));
        assertFalse(ValidationUtil.isValidPassword("12345"));
        assertFalse(ValidationUtil.isValidPassword(null));
    }

    @Test
    public void testCgpaValidation() {
        assertTrue(ValidationUtil.isValidCgpa("8.5"));
        assertTrue(ValidationUtil.isValidCgpa("10.0"));
        assertTrue(ValidationUtil.isValidCgpa("0.0"));
        assertFalse(ValidationUtil.isValidCgpa("-1.0"));
        assertFalse(ValidationUtil.isValidCgpa("10.5"));
        assertFalse(ValidationUtil.isValidCgpa("invalid"));
        assertFalse(ValidationUtil.isValidCgpa(null));
    }

    @Test
    public void testRollNumberValidation() {
        assertTrue(ValidationUtil.isValidRollNumber("CS202301"));
        assertFalse(ValidationUtil.isValidRollNumber(""));
        assertFalse(ValidationUtil.isValidRollNumber("   "));
        assertFalse(ValidationUtil.isValidRollNumber(null));
    }
}
