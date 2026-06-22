package com.quranhifd.backend.quran.infrastructure.in.web.exception;

import com.quranhifd.backend.quran.application.exception.AyahNotFoundException;
import com.quranhifd.backend.quran.application.exception.QuranDataIntegrityException;
import com.quranhifd.backend.quran.application.exception.SurahNotFoundException;
import com.quranhifd.backend.quran.infrastructure.in.web.controller.QuranController;
import com.quranhifd.backend.quran.infrastructure.in.web.dto.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = QuranController.class)
public class QuranExceptionHandler {

    @ExceptionHandler({SurahNotFoundException.class, AyahNotFoundException.class})
    public ResponseEntity<ApiErrorResponse> handleNotFound(RuntimeException ex) {
        String code = ex instanceof SurahNotFoundException ? "SURAH_NOT_FOUND" : "AYAH_NOT_FOUND";
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.of(code, ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.of("BAD_REQUEST", ex.getMessage()));
    }

    @ExceptionHandler(QuranDataIntegrityException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrity(QuranDataIntegrityException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiErrorResponse.of("QURAN_DATA_INTEGRITY", ex.getMessage()));
    }
}
