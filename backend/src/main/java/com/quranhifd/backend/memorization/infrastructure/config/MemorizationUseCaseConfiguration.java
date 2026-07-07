package com.quranhifd.backend.memorization.infrastructure.config;

import com.quranhifd.backend.memorization.application.port.in.command.*;
import com.quranhifd.backend.memorization.application.port.in.query.*;
import com.quranhifd.backend.memorization.application.port.out.ProgressPredictionPort;
import com.quranhifd.backend.memorization.application.port.out.QuranReferencePort;
import com.quranhifd.backend.memorization.application.service.MemorizationAccessPolicy;
import com.quranhifd.backend.memorization.application.service.SessionResultAssembler;
import com.quranhifd.backend.memorization.application.usecase.command.*;
import com.quranhifd.backend.memorization.application.usecase.query.*;
import com.quranhifd.backend.memorization.domain.repository.PlanRepository;
import com.quranhifd.backend.memorization.domain.repository.SessionRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakActivityLogRepository;
import com.quranhifd.backend.memorization.domain.repository.StreakRepository;
import com.quranhifd.backend.memorization.domain.service.SessionGenerator;
import com.quranhifd.backend.memorization.infrastructure.transaction.TransactionalMemorizationUseCases.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemorizationUseCaseConfiguration {

    // --- Services ---

    @Bean
    public SessionGenerator sessionGenerator() {
        return new SessionGenerator();
    }

    @Bean
    public MemorizationAccessPolicy memorizationAccessPolicy(
            PlanRepository planRepository,
            SessionRepository sessionRepository) {
        return new MemorizationAccessPolicy(planRepository, sessionRepository);
    }

    @Bean
    public SessionResultAssembler sessionResultAssembler(QuranReferencePort quranReferencePort) {
        return new SessionResultAssembler(quranReferencePort);
    }

    // --- Commands ---

    @Bean
    public AbandonSessionUseCase abandonSessionUseCase(
            MemorizationAccessPolicy accessPolicy,
            SessionRepository sessionRepository) {
        AbandonSessionUseCase delegate = new AbandonSessionUseCaseImpl(accessPolicy, sessionRepository);
        return new TransactionalAbandonSessionUseCase(delegate);
    }

    @Bean
    public AdvanceBlockPhaseUseCase advanceBlockPhaseUseCase(
            MemorizationAccessPolicy accessPolicy,
            SessionRepository sessionRepository,
            QuranReferencePort quranReferencePort) {
        AdvanceBlockPhaseUseCase delegate = new AdvanceBlockPhaseUseCaseImpl(accessPolicy, sessionRepository, quranReferencePort);
        return new TransactionalAdvanceBlockPhaseUseCase(delegate);
    }

    @Bean
    public ArchivePlanUseCase archivePlanUseCase(
            MemorizationAccessPolicy accessPolicy,
            PlanRepository planRepository) {
        ArchivePlanUseCase delegate = new ArchivePlanUseCaseImpl(accessPolicy, planRepository);
        return new TransactionalArchivePlanUseCase(delegate);
    }

    @Bean
    public CompleteSessionUseCase completeSessionUseCase(
            MemorizationAccessPolicy accessPolicy,
            SessionRepository sessionRepository,
            PlanRepository planRepository,
            StreakRepository streakRepository,
            StreakActivityLogRepository streakActivityLogRepository,
            QuranReferencePort quranReferencePort) {
        CompleteSessionUseCase delegate = new CompleteSessionUseCaseImpl(
                accessPolicy, sessionRepository, planRepository,
                streakRepository, streakActivityLogRepository, quranReferencePort);
        return new TransactionalCompleteSessionUseCase(delegate);
    }

    @Bean
    public CreatePlanUseCase createPlanUseCase(
            PlanRepository planRepository,
            StreakRepository streakRepository,
            QuranReferencePort quranReferencePort) {
        CreatePlanUseCase delegate = new CreatePlanUseCaseImpl(
                planRepository, streakRepository, quranReferencePort);
        return new TransactionalCreatePlanUseCase(delegate);
    }

    @Bean
    public ResetPlanUseCase resetPlanUseCase(
            MemorizationAccessPolicy accessPolicy,
            PlanRepository planRepository,
            SessionRepository sessionRepository,
            QuranReferencePort quranReferencePort) {
        ResetPlanUseCase delegate = new ResetPlanUseCaseImpl(
                accessPolicy, planRepository, sessionRepository, quranReferencePort);
        return new TransactionalResetPlanUseCase(delegate);
    }

    @Bean
    public UpdatePlanSettingsUseCase updatePlanSettingsUseCase(
            MemorizationAccessPolicy accessPolicy,
            PlanRepository planRepository,
            QuranReferencePort quranReferencePort) {
        UpdatePlanSettingsUseCase delegate = new UpdatePlanSettingsUseCaseImpl(
                accessPolicy, planRepository, quranReferencePort);
        return new TransactionalUpdatePlanSettingsUseCase(delegate);
    }

    @Bean
    public SaveSurahUseCase saveSurahUseCase(
            MemorizationAccessPolicy accessPolicy,
            PlanRepository planRepository,
            SessionRepository sessionRepository,
            QuranReferencePort quranReferencePort) {
        SaveSurahUseCase delegate = new SaveSurahUseCaseImpl(
                accessPolicy, planRepository, sessionRepository, quranReferencePort);
        return new TransactionalSaveSurahUseCase(delegate);
    }

    @Bean
    public UnsaveSurahUseCase unsaveSurahUseCase(
            MemorizationAccessPolicy accessPolicy,
            PlanRepository planRepository,
            SessionRepository sessionRepository,
            QuranReferencePort quranReferencePort) {
        UnsaveSurahUseCase delegate = new UnsaveSurahUseCaseImpl(
                accessPolicy, planRepository, sessionRepository, quranReferencePort);
        return new TransactionalUnsaveSurahUseCase(delegate);
    }

    // --- Queries ---

    @Bean
    public AdminGetStudentProgressUseCase adminGetStudentProgressUseCase(
            GetPlanProgressUseCase getPlanProgressUseCase) {
        return new AdminGetStudentProgressUseCaseImpl(getPlanProgressUseCase);
    }

    @Bean
    public AdminGetStudentStreakUseCase adminGetStudentStreakUseCase(
            GetStudentStreakUseCase getStudentStreakUseCase) {
        return new AdminGetStudentStreakUseCaseImpl(getStudentStreakUseCase);
    }

    @Bean
    public AdminListStudentPlansUseCase adminListStudentPlansUseCase(
            ListStudentPlansUseCase listStudentPlansUseCase) {
        return new AdminListStudentPlansUseCaseImpl(listStudentPlansUseCase);
    }

    @Bean
    public GetActivePlanUseCase getActivePlanUseCase(PlanRepository planRepository) {
        return new GetActivePlanUseCaseImpl(planRepository);
    }

    @Bean
    public GetActiveSessionUseCase getActiveSessionUseCase(
            MemorizationAccessPolicy accessPolicy,
            SessionRepository sessionRepository,
            SessionResultAssembler sessionResultAssembler) {
        return new GetActiveSessionUseCaseImpl(accessPolicy, sessionRepository, sessionResultAssembler);
    }

    @Bean
    public GetLastCompletedSessionUseCase getLastCompletedSessionUseCase(
            MemorizationAccessPolicy accessPolicy,
            SessionRepository sessionRepository,
            SessionResultAssembler sessionResultAssembler) {
        return new GetLastCompletedSessionUseCaseImpl(accessPolicy, sessionRepository, sessionResultAssembler);
    }

    @Bean
    public GetMemorizationDashboardUseCase getMemorizationDashboardUseCase(
            GetActivePlanUseCase getActivePlanUseCase,
            GetPlanProgressUseCase getPlanProgressUseCase,
            GetActiveSessionUseCase getActiveSessionUseCase,
            GetLastCompletedSessionUseCase getLastCompletedSessionUseCase,
            GetStudentStreakUseCase getStudentStreakUseCase,
            GetStreakHistoryUseCase getStreakHistoryUseCase) {
        return new GetMemorizationDashboardUseCaseImpl(
                getActivePlanUseCase, getPlanProgressUseCase,
                getActiveSessionUseCase, getLastCompletedSessionUseCase,
                getStudentStreakUseCase, getStreakHistoryUseCase);
    }

    @Bean
    public GetNextSessionUseCase getNextSessionUseCase(
            MemorizationAccessPolicy accessPolicy,
            SessionRepository sessionRepository,
            SessionGenerator sessionGenerator,
            QuranReferencePort quranReferencePort,
            SessionResultAssembler sessionResultAssembler) {
        return new GetNextSessionUseCaseImpl(
                accessPolicy, sessionRepository, sessionGenerator,
                quranReferencePort, sessionResultAssembler);
    }

    @Bean
    public GetPlanDetailsUseCase getPlanDetailsUseCase(MemorizationAccessPolicy accessPolicy) {
        return new GetPlanDetailsUseCaseImpl(accessPolicy);
    }

    @Bean
    public GetPlanProgressUseCase getPlanProgressUseCase(
            MemorizationAccessPolicy accessPolicy,
            QuranReferencePort quranReferencePort) {
        return new GetPlanProgressUseCaseImpl(accessPolicy, quranReferencePort);
    }

    @Bean
    public GetProgressPredictionUseCase getProgressPredictionUseCase(
            MemorizationAccessPolicy accessPolicy,
            SessionRepository sessionRepository,
            StreakRepository streakRepository,
            StreakActivityLogRepository streakActivityLogRepository,
            QuranReferencePort quranReferencePort,
            ProgressPredictionPort progressPredictionPort) {
        return new GetProgressPredictionUseCaseImpl(
                accessPolicy,
                sessionRepository,
                streakRepository,
                streakActivityLogRepository,
                quranReferencePort,
                progressPredictionPort
        );
    }

    @Bean
    public GetSessionDetailsUseCase getSessionDetailsUseCase(
            MemorizationAccessPolicy accessPolicy,
            SessionResultAssembler sessionResultAssembler) {
        return new GetSessionDetailsUseCaseImpl(accessPolicy, sessionResultAssembler);
    }

    @Bean
    public GetStreakHistoryUseCase getStreakHistoryUseCase(
            StreakActivityLogRepository repository) {
        return new GetStreakHistoryUseCaseImpl(repository);
    }

    @Bean
    public GetStudentStreakUseCase getStudentStreakUseCase(StreakRepository streakRepository) {
        return new GetStudentStreakUseCaseImpl(streakRepository);
    }

    @Bean
    public ListSavedSurahsUseCase listSavedSurahsUseCase(MemorizationAccessPolicy accessPolicy) {
        return new ListSavedSurahsUseCaseImpl(accessPolicy);
    }

    @Bean
    public ListStudentPlansUseCase listStudentPlansUseCase(PlanRepository planRepository) {
        return new ListStudentPlansUseCaseImpl(planRepository);
    }

}
