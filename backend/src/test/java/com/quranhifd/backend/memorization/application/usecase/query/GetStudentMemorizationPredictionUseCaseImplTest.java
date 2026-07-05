package com.quranhifd.backend.memorization.application.usecase.query;

import com.quranhifd.backend.memorization.application.dto.MemorizationPredictionResult;
import com.quranhifd.backend.memorization.application.dto.StudentMemorizationPredictionProfile;
import com.quranhifd.backend.memorization.application.exception.InsufficientPredictionDataException;
import com.quranhifd.backend.memorization.application.exception.StudentNotFoundException;
import com.quranhifd.backend.memorization.application.port.out.MemorizationPredictionAiPort;
import com.quranhifd.backend.memorization.application.port.out.StudentMemorizationPredictionQueryPort;
import com.quranhifd.backend.memorization.domain.values.Direction;
import com.quranhifd.backend.memorization.domain.values.PlanStatus;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GetStudentMemorizationPredictionUseCaseImplTest {

    private final StudentMemorizationPredictionQueryPort queryPort = mock(StudentMemorizationPredictionQueryPort.class);
    private final MemorizationPredictionAiPort predictionAiPort = mock(MemorizationPredictionAiPort.class);
    private final GetStudentMemorizationPredictionUseCaseImpl useCase =
            new GetStudentMemorizationPredictionUseCaseImpl(queryPort, predictionAiPort);

    @Test
    void returnsAiPredictionWhenProfileHasCompletedSession() {
        UUID studentId = UUID.randomUUID();
        StudentMemorizationPredictionProfile profile = profileWithFinishedSessions(studentId, 1);
        MemorizationPredictionResult expected = new MemorizationPredictionResult(
                18,
                LocalDate.of(2028, 1, 15),
                MemorizationPredictionResult.ConfidenceLevel.High,
                42.7,
                "Progress is steady.",
                List.of("Keep the same daily rhythm.")
        );
        when(queryPort.findPredictionProfile(studentId)).thenReturn(Optional.of(profile));
        when(predictionAiPort.predict(profile)).thenReturn(expected);

        MemorizationPredictionResult result = useCase.execute(studentId);

        assertEquals(expected, result);
        verify(predictionAiPort).predict(profile);
    }

    @Test
    void throwsStudentNotFoundWhenProfileDoesNotExist() {
        UUID studentId = UUID.randomUUID();
        when(queryPort.findPredictionProfile(studentId)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> useCase.execute(studentId));
        verifyNoInteractions(predictionAiPort);
    }

    @Test
    void throwsInsufficientDataWhenNoSessionHasFinished() {
        UUID studentId = UUID.randomUUID();
        when(queryPort.findPredictionProfile(studentId)).thenReturn(Optional.of(profileWithFinishedSessions(studentId, 0)));

        assertThrows(InsufficientPredictionDataException.class, () -> useCase.execute(studentId));
        verifyNoInteractions(predictionAiPort);
    }

    private StudentMemorizationPredictionProfile profileWithFinishedSessions(UUID studentId, int finishedSessions) {
        return new StudentMemorizationPredictionProfile(
                new StudentMemorizationPredictionProfile.StudentSnapshot(studentId, "Mouad", "en", null),
                new StudentMemorizationPredictionProfile.PlanSnapshot(
                        UUID.randomUUID(),
                        PlanStatus.IN_PROGRESS,
                        Direction.FRONT_TO_BACK,
                        UUID.randomUUID(),
                        5,
                        2,
                        2,
                        10,
                        LocalDateTime.of(2026, 1, 1, 9, 0)
                ),
                new StudentMemorizationPredictionProfile.ProgressSnapshot(6236, 100, 0, 6136, 1.6),
                new StudentMemorizationPredictionProfile.StudyRhythmSnapshot(
                        finishedSessions,
                        finishedSessions * 10,
                        finishedSessions == 0 ? 0.0 : 10.0,
                        finishedSessions == 0 ? 0.0 : 5.0,
                        finishedSessions,
                        finishedSessions == 0 ? null : LocalDate.of(2026, 1, 2),
                        finishedSessions == 0 ? null : LocalDate.of(2026, 1, 2)
                ),
                finishedSessions == 0 ? List.of() : List.of(new StudentMemorizationPredictionProfile.SessionSnapshot(
                        UUID.randomUUID(),
                        SessionStatus.FINISHED,
                        10,
                        LocalDateTime.of(2026, 1, 2, 9, 0),
                        LocalDateTime.of(2026, 1, 2, 9, 30)
                )),
                List.of(LocalDate.of(2026, 1, 2)),
                List.of(),
                List.of(),
                List.of()
        );
    }
}
