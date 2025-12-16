package com.synkup.campus.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CampusNameValidatorTest {

    @InjectMocks
    private CampusNameValidator validator;

    @Test
    void testValidate_ValidName() {
        CampusNameValidator.ValidationResult result = validator.validate("Test Campus");
        assertTrue(result.isValid());
    }

    @Test
    void testValidate_TooShort() {
        CampusNameValidator.ValidationResult result = validator.validate("A");
        assertFalse(result.isValid());
    }

    @Test
    void testValidate_TooLong() {
        String longName = "A".repeat(101);
        CampusNameValidator.ValidationResult result = validator.validate(longName);
        assertFalse(result.isValid());
    }

    @Test
    void testValidate_NullName() {
        CampusNameValidator.ValidationResult result = validator.validate(null);
        assertFalse(result.isValid());
    }

    @Test
    void testValidate_EmptyName() {
        CampusNameValidator.ValidationResult result = validator.validate("");
        assertFalse(result.isValid());
    }
}

