package com.quranhifd.backend.memorization.infrastructure.transaction;

import com.quranhifd.backend.memorization.application.dto.AdvanceBlockPhaseInput;
import com.quranhifd.backend.memorization.application.dto.BlockResult;
import com.quranhifd.backend.memorization.application.dto.CreatePlanInput;
import com.quranhifd.backend.memorization.application.dto.PlanDetailsResult;
import com.quranhifd.backend.memorization.application.dto.UpdatePlanSettingsInput;
import com.quranhifd.backend.memorization.application.port.in.command.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class TransactionalMemorizationUseCases {

    public static class TransactionalAbandonSessionUseCase implements AbandonSessionUseCase {
        private final AbandonSessionUseCase delegate;

        public TransactionalAbandonSessionUseCase(AbandonSessionUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public void execute(UUID studentId, UUID sessionId) {
            delegate.execute(studentId, sessionId);
        }
    }

    public static class TransactionalArchivePlanUseCase implements ArchivePlanUseCase {
        private final ArchivePlanUseCase delegate;

        public TransactionalArchivePlanUseCase(ArchivePlanUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public void execute(UUID studentId, UUID planId) {
            delegate.execute(studentId, planId);
        }
    }

    public static class TransactionalCompleteSessionUseCase implements CompleteSessionUseCase {
        private final CompleteSessionUseCase delegate;

        public TransactionalCompleteSessionUseCase(CompleteSessionUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public void execute(UUID studentId, UUID sessionId) {
            delegate.execute(studentId, sessionId);
        }
    }

    public static class TransactionalCreatePlanUseCase implements CreatePlanUseCase {
        private final CreatePlanUseCase delegate;

        public TransactionalCreatePlanUseCase(CreatePlanUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public UUID execute(CreatePlanInput input) {
            return delegate.execute(input);
        }
    }

    public static class TransactionalResetPlanUseCase implements ResetPlanUseCase {
        private final ResetPlanUseCase delegate;

        public TransactionalResetPlanUseCase(ResetPlanUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public void execute(UUID studentId, UUID planId) {
            delegate.execute(studentId, planId);
        }
    }

    public static class TransactionalUpdatePlanSettingsUseCase implements UpdatePlanSettingsUseCase {
        private final UpdatePlanSettingsUseCase delegate;

        public TransactionalUpdatePlanSettingsUseCase(UpdatePlanSettingsUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public PlanDetailsResult execute(UpdatePlanSettingsInput input) {
            return delegate.execute(input);
        }
    }

    public static class TransactionalSaveSurahUseCase implements SaveSurahUseCase {
        private final SaveSurahUseCase delegate;

        public TransactionalSaveSurahUseCase(SaveSurahUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public void execute(UUID studentId, UUID planId, int surahRank) {
            delegate.execute(studentId, planId, surahRank);
        }
    }

    public static class TransactionalUnsaveSurahUseCase implements UnsaveSurahUseCase {
        private final UnsaveSurahUseCase delegate;

        public TransactionalUnsaveSurahUseCase(UnsaveSurahUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public void execute(UUID studentId, UUID planId, int surahRank) {
            delegate.execute(studentId, planId, surahRank);
        }
    }

    public static class TransactionalAdvanceBlockPhaseUseCase implements AdvanceBlockPhaseUseCase {
        private final AdvanceBlockPhaseUseCase delegate;

        public TransactionalAdvanceBlockPhaseUseCase(AdvanceBlockPhaseUseCase delegate) {
            this.delegate = delegate;
        }

        @Override
        @Transactional
        public BlockResult execute(AdvanceBlockPhaseInput input) {
            return delegate.execute(input);
        }
    }
}
