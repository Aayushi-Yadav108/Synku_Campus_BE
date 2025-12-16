package com.synkup.campus.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EmailValidatorTest {

    @InjectMocks
    private EmailValidator emailValidator;

    @Test
    void testValidate_ValidEmail() {
        EmailValidator.ValidationResult result = emailValidator.validate("test@example.com");
        assertTrue(result.isValid());
    }

    @Test
    void testValidate_InvalidEmail() {
        EmailValidator.ValidationResult result = emailValidator.validate("invalid-email");
        assertFalse(result.isValid());
        assertNotNull(result.getMessage());
    }

    @Test
    void testValidate_NullEmail() {
        EmailValidator.ValidationResult result = emailValidator.validate(null);
        assertFalse(result.isValid());
    }

    @Test
    void testValidate_EmptyEmail() {
        EmailValidator.ValidationResult result = emailValidator.validate("");
        assertFalse(result.isValid());
    }
}

