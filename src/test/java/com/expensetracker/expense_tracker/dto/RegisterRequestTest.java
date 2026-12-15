package com.expensetracker.expense_tracker.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterRequestTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void validRequest_hasNoViolations() {
        RegisterRequest request = new RegisterRequest("Asha", "asha@gmail.com", "Secret123");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    void blankName_isRejected() {
        RegisterRequest request = new RegisterRequest("  ", "asha@gmail.com", "Secret123");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
    }

    @Test
    void invalidEmail_isRejected() {
        RegisterRequest request = new RegisterRequest("Asha", "not-an-email", "Secret123");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
    }

    @Test
    void weakPassword_isRejected() {
        RegisterRequest request = new RegisterRequest("Asha", "asha@gmail.com", "abc");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);

        assertTrue(violations.size() >= 1);
    }

    @Test
    void passwordWithoutNumber_isRejected() {
        RegisterRequest request = new RegisterRequest("Asha", "asha@gmail.com", "OnlyLetters");

        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
    }
}