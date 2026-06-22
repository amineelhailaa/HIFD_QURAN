package com.quranhifd.backend.identity.infrastructure.in.web.exception;

import com.quranhifd.backend.identity.infrastructure.in.web.controller.UserProfileController;
import com.quranhifd.backend.identity.infrastructure.in.web.dto.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {UserProfileController.class})
public class IdentityExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleBadRequest(IllegalArgumentException ex) {
        String code = "BAD_REQUEST";
        if (ex.getMessage().contains("not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiErrorResponse.of("USER_PROFILE_NOT_FOUND", ex.getMessage()));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.of(code, ex.getMessage()));
    }
}
