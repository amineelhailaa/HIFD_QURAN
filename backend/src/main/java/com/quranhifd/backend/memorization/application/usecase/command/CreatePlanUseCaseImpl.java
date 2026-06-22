package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.dto.CreatePlanInput;
import com.quranhifd.backend.memorization.application.exception.ActivePlanExistsException;
import com.quranhifd.backend.memorization.application.exception.ReciterNotFoundException;
import com.quranhifd.backend.memorization.application.port.in.command.CreatePlanUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.model.Streak;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakRepository;
import com.quranhifd.backend.memorization.domain.values.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CreatePlanUseCaseImpl implements CreatePlanUseCase {

    private final PlanRepository planRepository;
    private final StreakRepository streakRepository;
    private final QuranReferencePort quranReferencePort;

    public CreatePlanUseCaseImpl(PlanRepository planRepository,
                                 StreakRepository streakRepository,
                                 QuranReferencePort quranReferencePort) {
        this.planRepository = planRepository;
        this.streakRepository = streakRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    @Transactional
    public PlanId execute(CreatePlanInput input) {
        StudentId studentId = new StudentId(input.studentId());

        if (!quranReferencePort.reciterExists(input.reciterId())) {
            throw new ReciterNotFoundException(input.reciterId());
        }

        boolean hasActivePlan = planRepository.findAllByStudentId(studentId).stream()
                .anyMatch(p -> p.getStatus() == PlanStatus.IN_PROGRESS);
        if (hasActivePlan) {
            throw new ActivePlanExistsException(studentId);
        }

        List<SurahBoundaryData> data = quranReferencePort.getAllSurahBoundaries();
        List<SurahBoundary> boundaries = data.stream()
                .map(d -> new SurahBoundary(d.surahRank(), d.ayahCount()))
                .toList();

        Plan plan = Plan.create(
                new PlanId(UUID.randomUUID()),
                studentId,
                new ReciterId(input.reciterId()),
                input.direction(),
                new AyahsPerBlock(input.ayahsPerBlock()),
                new BlocksPerSession(input.blocksPerSession()),
                boundaries,
                LocalDateTime.now()
        );

        plan = planRepository.save(plan);

        streakRepository.findByStudentId(studentId)
                .orElseGet(() -> streakRepository.save(Streak.create(studentId)));

        return plan.getId();
    }
}
