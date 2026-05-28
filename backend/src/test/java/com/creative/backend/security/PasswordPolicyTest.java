package com.creative.backend.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordPolicyTest {

    private final PasswordPolicy passwordPolicy = new PasswordPolicy();

    @Test
    void acceptsPasswordWithLettersAndDigitsWithinLengthLimit() {
        assertTrue(passwordPolicy.isValid("ChangeMe123"));
    }

    @Test
    void rejectsPasswordWithoutLettersOrDigits() {
        assertFalse(passwordPolicy.isValid("12345678"));
        assertFalse(passwordPolicy.isValid("password"));
    }

    @Test
    void rejectsPasswordOutsideLengthLimit() {
        assertFalse(passwordPolicy.isValid("Abc123"));
        assertFalse(passwordPolicy.isValid("A1".repeat(33)));
    }
}
