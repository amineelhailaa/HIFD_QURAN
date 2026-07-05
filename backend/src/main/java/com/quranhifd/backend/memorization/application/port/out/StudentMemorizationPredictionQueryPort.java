package com.quranhifd.backend.memorization.application.port.out;

import com.quranhifd.backend.memorization.application.dto.StudentMemorizationPredictionProfile;

import java.util.Optional;
import java.util.UUID;

public interface StudentMemorizationPredictionQueryPort {
    Optional<StudentMemorizationPredictionProfile> findPredictionProfile(UUID studentId);
}
