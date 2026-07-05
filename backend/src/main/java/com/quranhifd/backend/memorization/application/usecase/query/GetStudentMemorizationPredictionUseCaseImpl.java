package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.MemorizationPredictionResult;
import com.quranhifd.backend.memorization.application.dto.StudentMemorizationPredictionProfile;
import com.quranhifd.backend.memorization.application.exception.InsufficientPredictionDataException;
import com.quranhifd.backend.memorization.application.exception.StudentNotFoundException;
import com.quranhifd.backend.memorization.application.port.in.query.GetStudentMemorizationPredictionUseCase;
import com.quranhifd.backend.memorization.application.port.out.MemorizationPredictionAiPort;
import com.quranhifd.backend.memorization.application.port.out.StudentMemorizationPredictionQueryPort;

import java.util.UUID;

public class GetStudentMemorizationPredictionUseCaseImpl implements GetStudentMemorizationPredictionUseCase {

    private final StudentMemorizationPredictionQueryPort queryPort;
    private final MemorizationPredictionAiPort predictionAiPort;

    public GetStudentMemorizationPredictionUseCaseImpl(
            StudentMemorizationPredictionQueryPort queryPort,
            MemorizationPredictionAiPort predictionAiPort
    ) {
        this.queryPort = queryPort;
        this.predictionAiPort = predictionAiPort;
    }

    @Override
    public MemorizationPredictionResult execute(UUID studentId) {
        StudentMemorizationPredictionProfile profile = queryPort.findPredictionProfile(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));

        if (profile.studyRhythm().finishedSessions() == 0) {
            throw new InsufficientPredictionDataException(studentId);
        }

        return predictionAiPort.predict(profile);
    }
}
