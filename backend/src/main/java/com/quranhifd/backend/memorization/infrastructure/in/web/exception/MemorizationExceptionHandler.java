package com.quranhifd.backend.memorization.infrastructure.in.web.exception;

import com.quranhifd.backend.memorization.application.exception.*;
import com.quranhifd.backend.memorization.domain.exception.*;
import com.quranhifd.backend.memorization.infrastructure.in.web.controller.AdminMemorizationController;
import com.quranhifd.backend.memorization.infrastructure.in.web.controller.MemorizationPlanController;
import com.quranhifd.backend.memorization.infrastructure.in.web.controller.MemorizationSessionController;
import com.quranhifd.backend.memorization.infrastructure.in.web.controller.MemorizationStreakController;
import com.quranhifd.backend.memorization.infrastructure.in.web.controller.StudentMemorizationPredictionController;
import com.quranhifd.backend.memorization.infrastructure.in.web.dto.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {
        MemorizationPlanController.class,
        MemorizationSessionController.class,
        MemorizationStreakController.class,
        AdminMemorizationController.class,
        StudentMemorizationPredictionController.class
})
public class MemorizationExceptionHandler {

    @ExceptionHandler(PlanNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handlePlanNotFound(PlanNotFoundException ex) {
        return notFound("PLAN_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(SessionNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleSessionNotFound(SessionNotFoundException ex) {
        return notFound("SESSION_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(ReciterNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleReciterNotFound(ReciterNotFoundException ex) {
        return notFound("RECITER_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(QuranReferenceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleQuranReferenceNotFound(QuranReferenceNotFoundException ex) {
        return notFound("QURAN_REFERENCE_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleStudentNotFound(StudentNotFoundException ex) {
        return notFound("STUDENT_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(MissingMemorizationPlanException.class)
    public ResponseEntity<ApiErrorResponse> handleMissingMemorizationPlan(MissingMemorizationPlanException ex) {
        return notFound("MISSING_MEMORIZATION_PLAN", ex.getMessage());
    }

    @ExceptionHandler(ActivePlanExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleActivePlanExists(ActivePlanExistsException ex) {
        return conflict("ACTIVE_PLAN_EXISTS", ex.getMessage());
    }

    @ExceptionHandler(InvalidPhaseTransitionException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidPhaseTransition(InvalidPhaseTransitionException ex) {
        return conflict("INVALID_PHASE_TRANSITION", ex.getMessage());
    }

    @ExceptionHandler(SaveRejectedException.class)
    public ResponseEntity<ApiErrorResponse> handleSaveRejected(SaveRejectedException ex) {
        return conflict("SAVE_REJECTED", ex.getMessage());
    }

    @ExceptionHandler(UnsaveRejectedException.class)
    public ResponseEntity<ApiErrorResponse> handleUnsaveRejected(UnsaveRejectedException ex) {
        return conflict("UNSAVE_REJECTED", ex.getMessage());
    }

    @ExceptionHandler(SessionStaleException.class)
    public ResponseEntity<ApiErrorResponse> handleSessionStale(SessionStaleException ex) {
        return conflict("SESSION_STALE", ex.getMessage());
    }

    @ExceptionHandler(PlanResetRejectedException.class)
    public ResponseEntity<ApiErrorResponse> handlePlanResetRejected(PlanResetRejectedException ex) {
        return conflict("PLAN_RESET_REJECTED", ex.getMessage());
    }

    @ExceptionHandler(InsufficientPredictionDataException.class)
    public ResponseEntity<ApiErrorResponse> handleInsufficientPredictionData(InsufficientPredictionDataException ex) {
        return ResponseEntity.unprocessableEntity()
                .body(ApiErrorResponse.of("INSUFFICIENT_PREDICTION_DATA", ex.getMessage()));
    }

    @ExceptionHandler(AiPredictionUnavailableException.class)
    public ResponseEntity<ApiErrorResponse> handleAiPredictionUnavailable(AiPredictionUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiErrorResponse.of("AI_PREDICTION_UNAVAILABLE", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.of("BAD_REQUEST", ex.getMessage()));
    }

    private ResponseEntity<ApiErrorResponse> notFound(String code, String message) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiErrorResponse.of(code, message));
    }

    private ResponseEntity<ApiErrorResponse> conflict(String code, String message) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiErrorResponse.of(code, message));
    }
}
