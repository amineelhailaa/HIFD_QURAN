package com.quranhifd.backend.memorization.domain.model;

import com.quranhifd.backend.memorization.domain.exception.PlanResetRejectedException;
import com.quranhifd.backend.memorization.domain.exception.PlanSettingsUpdateRejectedException;
import com.quranhifd.backend.memorization.domain.exception.SaveRejectedException;
import com.quranhifd.backend.memorization.domain.exception.SessionStaleException;
import com.quranhifd.backend.memorization.domain.exception.UnsaveRejectedException;
import com.quranhifd.backend.memorization.domain.service.PositionComputer;
import com.quranhifd.backend.memorization.domain.values.*;

import java.time.LocalDateTime;
import java.util.*;

public class Plan {

    private final PlanId id;
    private final StudentId studentId;
    private ReciterId reciterId;
    private final Direction direction;
    private AyahsPerBlock ayahsPerBlock;
    private BlocksPerSession blocksPerSession;
    private final LocalDateTime createdAt;
    private AyahRef currentPosition;
    private PlanStatus status;
    private final Map<AyahRef, ProgressStatus> ayahStates;
    private long ayahStatesVersion;

    /**
     * Private all-args constructor — no computation, just field assignment.
     * Use {@link #create} for new plans or {@link #reconstitute} for persistence.
     */
    private Plan(PlanId id, StudentId studentId, ReciterId reciterId, Direction direction,
                 AyahsPerBlock ayahsPerBlock, BlocksPerSession blocksPerSession,
                 AyahRef currentPosition, PlanStatus status,
                 Map<AyahRef, ProgressStatus> ayahStates,
                 long ayahStatesVersion, LocalDateTime createdAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.studentId = Objects.requireNonNull(studentId, "studentId must not be null");
        this.reciterId = Objects.requireNonNull(reciterId, "reciterId must not be null");
        this.direction = Objects.requireNonNull(direction, "direction must not be null");
        this.ayahsPerBlock = Objects.requireNonNull(ayahsPerBlock, "ayahsPerBlock must not be null");
        this.blocksPerSession = Objects.requireNonNull(blocksPerSession, "blocksPerSession must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        if (this.status == PlanStatus.IN_PROGRESS) {
            this.currentPosition = Objects.requireNonNull(currentPosition,
                    "currentPosition must not be null for an in-progress plan");
        } else {
            this.currentPosition = currentPosition;
        }
        this.ayahStates = new HashMap<>(Objects.requireNonNull(ayahStates, "ayahStates must not be null"));
        this.ayahStatesVersion = ayahStatesVersion;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    /**
     * Create a brand-new plan. Computes the starting position from the boundaries.
     */
    public static Plan create(PlanId id, StudentId studentId, ReciterId reciterId, Direction direction,
                              AyahsPerBlock ayahsPerBlock, BlocksPerSession blocksPerSession,
                              List<SurahBoundary> allSurahBoundaries,
                              LocalDateTime createdAt) {
        AyahRef start = startOfQuran(direction, allSurahBoundaries);
        AyahRef position = PositionComputer.compute(start, direction, Map.of(), allSurahBoundaries);
        return new Plan(id, studentId, reciterId, direction, ayahsPerBlock, blocksPerSession,
                position, PlanStatus.IN_PROGRESS, new HashMap<>(), 0L, createdAt);
    }

    /**
     * Reconstitute a plan from persistence. Trusts the stored state — no recomputation.
     */
    public static Plan reconstitute(PlanId id, StudentId studentId, ReciterId reciterId, Direction direction,
                                    AyahsPerBlock ayahsPerBlock, BlocksPerSession blocksPerSession,
                                    AyahRef currentPosition, PlanStatus status,
                                    Map<AyahRef, ProgressStatus> ayahStates,
                                    long ayahStatesVersion, LocalDateTime createdAt) {
        return new Plan(id, studentId, reciterId, direction, ayahsPerBlock, blocksPerSession,
                currentPosition, status, ayahStates, ayahStatesVersion, createdAt);
    }

    public void saveSurah(int surahRank, List<AyahRef> surahAyahRefs) {
        for (AyahRef ref : surahAyahRefs) {
            if (ayahStates.get(ref) == ProgressStatus.MEMORIZED) {
                throw new SaveRejectedException(surahRank);
            }
        }
        for (AyahRef ref : surahAyahRefs) {
            ayahStates.put(ref, ProgressStatus.SKIPPED);
        }
        ayahStatesVersion++;
    }

    public void unsaveSurah(int surahRank, List<AyahRef> surahAyahRefs) {
        for (AyahRef ref : surahAyahRefs) {
            if (ayahStates.get(ref) == ProgressStatus.MEMORIZED) {
                throw new UnsaveRejectedException(surahRank);
            }
        }
        for (AyahRef ref : surahAyahRefs) {
            ayahStates.remove(ref);
        }
        ayahStatesVersion++;
    }

    /**
     * Complete a session against this plan. Enforces the staleness invariant:
     * the session must have been generated from the same plan version.
     * Only the Plan aggregate decides whether the session is valid — no caller
     * can bypass this check.
     *
     * @param completedAt timestamp for session completion — supplied by the caller
     */
    public void completeSession(Session session, List<SurahBoundary> allSurahBoundaries,
                                LocalDateTime completedAt) {
        if (session.getPlanAyahStatesVersion() != this.ayahStatesVersion) {
            throw new SessionStaleException(
                    session.getId(), this.id,
                    session.getPlanAyahStatesVersion(), this.ayahStatesVersion
            );
        }
        session.finish(completedAt);
        markProgress(session.getLastAyahRef(), allSurahBoundaries);
        recomputePosition(allSurahBoundaries);
    }

    /**
     * Mark ayahs from currentPosition through lastAyahRef as MEMORIZED.
     */
    private void markProgress(AyahRef lastAyahRef, List<SurahBoundary> allSurahBoundaries) {
        AyahRef walker = currentPosition;
        while (walker != null && !isPast(walker, lastAyahRef)) {
            ayahStates.put(walker, ProgressStatus.MEMORIZED);
            walker = PositionComputer.nextAyahRef(walker, direction, allSurahBoundaries);
        }
        ayahStates.put(lastAyahRef, ProgressStatus.MEMORIZED);
        ayahStatesVersion++;
    }

    /**
     * Reset this plan back to its initial state: clears all ayah states (both
     * MEMORIZED progress and SKIPPED saved surahs) and moves the position back
     * to the start of the Quran. Only an IN_PROGRESS plan can be reset — a
     * COMPLETED plan is kept as history.
     */
    public void reset(List<SurahBoundary> allSurahBoundaries) {
        if (status != PlanStatus.IN_PROGRESS) {
            throw new PlanResetRejectedException(id, status);
        }
        ayahStates.clear();
        this.currentPosition = PositionComputer.compute(
                startOfQuran(direction, allSurahBoundaries),
                direction,
                ayahStates,
                allSurahBoundaries
        );
        this.status = PlanStatus.IN_PROGRESS;
        ayahStatesVersion++;
    }

    public void recomputePosition(List<SurahBoundary> allSurahBoundaries) {
        AyahRef nextPosition = PositionComputer.compute(
                startOfQuran(direction, allSurahBoundaries),
                direction,
                ayahStates,
                allSurahBoundaries
        );
        this.currentPosition = nextPosition;
        this.status = nextPosition == null ? PlanStatus.COMPLETED : PlanStatus.IN_PROGRESS;
    }

    public void archive() {
        this.status = PlanStatus.ARCHIVED;
    }

    public void updateSettings(ReciterId reciterId, AyahsPerBlock ayahsPerBlock,
                               BlocksPerSession blocksPerSession) {
        if (status != PlanStatus.IN_PROGRESS) {
            throw new PlanSettingsUpdateRejectedException(id, status);
        }

        this.reciterId = Objects.requireNonNull(reciterId, "reciterId must not be null");
        this.ayahsPerBlock = Objects.requireNonNull(ayahsPerBlock, "ayahsPerBlock must not be null");
        this.blocksPerSession = Objects.requireNonNull(blocksPerSession, "blocksPerSession must not be null");
    }

    private boolean isPast(AyahRef walker, AyahRef target) {
        if (direction == Direction.FRONT_TO_BACK) {
            if (walker.surahRank() > target.surahRank()) return true;
            return walker.surahRank() == target.surahRank()
                    && walker.ayahRankInSurah() > target.ayahRankInSurah();
        } else {
            if (walker.surahRank() < target.surahRank()) return true;
            return walker.surahRank() == target.surahRank()
                    && walker.ayahRankInSurah() < target.ayahRankInSurah();
        }
    }

    private static AyahRef startOfQuran(Direction direction, List<SurahBoundary> boundaries) {
        if (direction == Direction.FRONT_TO_BACK) {
            return new AyahRef(1, 1);
        } else {
            SurahBoundary last = boundaries.get(boundaries.size() - 1);
            return new AyahRef(last.surahRank(), last.ayahCount());
        }
    }

    public PlanId getId() { return id; }
    public StudentId getStudentId() { return studentId; }
    public ReciterId getReciterId() { return reciterId; }
    public Direction getDirection() { return direction; }
    public AyahsPerBlock getAyahsPerBlock() { return ayahsPerBlock; }
    public BlocksPerSession getBlocksPerSession() { return blocksPerSession; }
    public AyahRef getCurrentPosition() { return currentPosition; }
    public PlanStatus getStatus() { return status; }
    public boolean isCompleted() { return status == PlanStatus.COMPLETED; }
    public Map<AyahRef, ProgressStatus> getAyahStates() { return Collections.unmodifiableMap(ayahStates); }
    public long getAyahStatesVersion() { return ayahStatesVersion; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
