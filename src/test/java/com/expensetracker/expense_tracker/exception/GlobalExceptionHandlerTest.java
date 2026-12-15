package com.expensetracker.expense_tracker.exception;

import com.expensetracker.expense_tracker.dto.ApiError;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void notFound_returns404() {
        ResponseEntity<ApiError> response =
                handler.handleNotFound(new ResourceNotFoundException("Category not found"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Category not found", response.getBody().message());
        assertEquals(404, response.getBody().status());
    }

    @Test
    void duplicate_returns409() {
        ResponseEntity<ApiError> response =
                handler.handleDuplicate(new DuplicateResourceException("Email already registered"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Email already registered", response.getBody().message());
    }

    @Test
    void badRequest_returns400() {
        ResponseEntity<ApiError> response =
                handler.handleBadRequest(new BadRequestException("Invalid date range"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().fieldErrors().isEmpty());
    }

    @Test
    void unexpected_returns500_withoutLeakingDetails() {
        ResponseEntity<ApiError> response =
                handler.handleUnexpected(new RuntimeException("database password is root"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Something went wrong. Please try again later.", response.getBody().message());
    }
}