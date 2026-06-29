package com.quranhifd.backend.identity.infrastructure.in.web.exception;

import com.quranhifd.backend.identity.domain.exception.UserProfileNotFoundException;
import com.quranhifd.backend.identity.domain.exception.SignupRoleAlreadySelectedException;
import com.quranhifd.backend.identity.infrastructure.in.web.controller.UserProfileController;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {UserProfileController.class})
public class IdentityExceptionHandler {

    @ExceptionHandler(UserProfileNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(UserProfileNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.of("USER_PROFILE_NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.of("BAD_REQUEST", ex.getMessage()));
    }

    @ExceptionHandler(SignupRoleAlreadySelectedException.class)
    public ResponseEntity<ApiErrorResponse> handleConflict(SignupRoleAlreadySelectedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiErrorResponse.of("SIGNUP_ROLE_ALREADY_SELECTED", ex.getMessage()));
    }
}
