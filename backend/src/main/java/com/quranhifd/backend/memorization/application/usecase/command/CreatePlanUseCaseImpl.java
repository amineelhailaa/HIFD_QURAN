package com.quranhifd.backend.memorization.application.usecase.command;

import com.quranhifd.backend.memorization.application.dto.CreatePlanInput;
import com.quranhifd.backend.memorization.application.port.in.command.CreatePlanUseCase;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.port.out.model.SurahBoundaryData;
import com.quranhifd.backend.memorization.domain.model.Plan;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.values.AyahsPerBlock;
import com.quranhifd.backend.memorization.domain.values.BlocksPerSession;
import com.quranhifd.backend.memorization.domain.values.PlanId;
import com.quranhifd.backend.memorization.domain.values.StudentId;
import com.quranhifd.backend.memorization.domain.values.SurahBoundary;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CreatePlanUseCaseImpl implements CreatePlanUseCase {

    private final PlanRepository planRepository;
    private final QuranReferencePort quranReferencePort;

    public CreatePlanUseCaseImpl(PlanRepository planRepository, QuranReferencePort quranReferencePort) {
        this.planRepository = planRepository;
        this.quranReferencePort = quranReferencePort;
    }

    @Override
    public PlanId execute(CreatePlanInput input) {
        List<SurahBoundaryData> data = quranReferencePort.getAllSurahBoundaries();
        List<SurahBoundary> boundaries = data.stream()
                .map(d -> new SurahBoundary(d.surahRank(), d.ayahCount()))
                .toList();

        Plan plan = Plan.create(
                new PlanId(UUID.randomUUID()),
                new StudentId(input.studentId()),
                input.direction(),
                new AyahsPerBlock(input.ayahsPerBlock()),
                new BlocksPerSession(input.blocksPerSession()),
                boundaries,
                LocalDateTime.now()
        );

        plan = planRepository.save(plan);
        return plan.getId();
    }
}
