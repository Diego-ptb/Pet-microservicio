package com.petservice.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    // --- RuntimeException Tests ---

    @Test
    void handleRuntimeException_withMessage_returnsErrorResponse() {
        RuntimeException ex = new RuntimeException("Test error message");

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleRuntimeException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsEntry("error", "Test error message");
    }

    @Test
    void handleRuntimeException_withMessageAndCause_returnsErrorWithCause() {
        RuntimeException cause = new RuntimeException("Root cause");
        RuntimeException ex = new RuntimeException("Main error", cause);

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleRuntimeException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("error")).contains("Main error", "Root cause");
    }

    @Test
    void handleRuntimeException_nullMessage_returnsNullString() {
        RuntimeException ex = new RuntimeException();

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleRuntimeException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsKey("error");
    }

    // --- DataIntegrityViolationException Tests ---

    @Test
    void handleDataIntegrityViolation_withCause_returnsErrorResponse() {
        RuntimeException cause = new RuntimeException("Constraint violation");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("Data integrity", cause);

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleDataIntegrityViolation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("error"))
                .contains("Data integrity violation")
                .contains("Constraint violation");
    }

    @Test
    void handleDataIntegrityViolation_uniqueConstraint_returnsErrorResponse() {
        RuntimeException cause = new RuntimeException("Unique constraint violation");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("Email already exists", cause);

        ResponseEntity<Map<String, String>> response = exceptionHandler.handleDataIntegrityViolation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("error")).contains("Data integrity violation");
    }

    // --- MethodArgumentNotValidException Tests ---

    @Test
    void handleValidationExceptions_singleFieldError_returnsErrorMap() {
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("pet", "name", "Name is required");
        List<FieldError> errors = new ArrayList<>();
        errors.add(fieldError);

        when(bindingResult.getFieldErrors()).thenReturn(errors);

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleValidationExceptions(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody())
                .containsEntry("name", "Name is required");
    }

    @Test
    void handleValidationExceptions_multipleFieldErrors_returnsAllErrors() {
        BindingResult bindingResult = mock(BindingResult.class);
        List<FieldError> errors = new ArrayList<>();
        errors.add(new FieldError("pet", "name", "Name is required"));
        errors.add(new FieldError("pet", "age", "Age must be positive"));
        errors.add(new FieldError("pet", "type", "Type is required"));

        when(bindingResult.getFieldErrors()).thenReturn(errors);

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleValidationExceptions(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody())
                .containsEntry("name", "Name is required")
                .containsEntry("age", "Age must be positive")
                .containsEntry("type", "Type is required")
                .hasSize(3);
    }

    @Test
    void handleValidationExceptions_noFieldErrors_returnsEmptyMap() {
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(new ArrayList<>());

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleValidationExceptions(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEmpty();
    }
}
