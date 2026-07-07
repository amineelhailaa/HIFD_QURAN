package com.quranhifd.backend.memorization.infrastructure.out.prediction.langchain4j;

import com.quranhifd.backend.memorization.application.dto.ProgressPredictionInput;
import com.quranhifd.backend.memorization.application.exception.PredictionUnavailableException;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;

@Component
public class ProgressPredictionPromptTemplate {

    private final ObjectMapper objectMapper;

    public ProgressPredictionPromptTemplate(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String render(ProgressPredictionInput input) {
        try {
            String progressJson = objectMapper.writeValueAsString(SanitizedPredictionPrompt.from(input));
            LocalDate today = LocalDate.now();

            return """
                You are a data analyst estimating Quran memorization progress from a learner's activity history.
                Base every number and label strictly on the "Progress data" below — never invent facts, dates, or personal details.
                Today's date is %s. Use it as the anchor for all date and "days remaining" calculations.

                Reasoning approach (apply internally, do not include this reasoning in your output):
                1. Treat `pace` as the source of truth for deterministic math. Do not recalculate total Quran ayahs,
                   expected progress, missed plan days, or the planned daily target.
                2. Compare `pace.actualMemorizedAyahs` with `pace.expectedAyahsByNow` and `pace.paceDeltaAyahs`
                   to decide whether the learner is ahead, near target, or behind the plan.
                3. Use `pace.recentAverageAyahsPerActiveDay`, `pace.recentAverageAyahsPerCalendarDay`,
                   `recentCompletedSessions`, and `recentActivityDates` to judge the real recent rhythm.
                4. Judge consistencyRisk from `pace.missedPlanDays`, recent gaps, and the current `streak`.
                5. Recommend a realistic `recommendedDailyTarget.ayahsPerDay` from the plan target, pace gap,
                   remaining ayahs, and consistency. Avoid extreme jumps; if consistency is weak, prefer a smaller
                   sustainable increase over an aggressive catch-up target.
                6. Project `estimatedDaysRemaining` and `estimatedCompletionDate` using the learner's actual recent
                   rhythm when it is reliable; otherwise use `pace.estimatedDaysAtPlannedPace` with LOW confidence.
                7. If there are fewer than 3 relevant data points, or the activity history is too sparse or irregular
                   to detect a real trend, set "confidence" to LOW and use "UNKNOWN" for paceTrend/consistencyRisk
                   rather than guessing.

                Output rules:
                - Return ONLY valid JSON matching the schema exactly. No Markdown fences, no comments, no prose outside the JSON.
                - Enum fields must use exactly one of the listed values — no synonyms, no extra text.
                - "estimatedDaysRemaining" must be a non-negative integer.
                - "estimatedCompletionDate" must be on or after %s.
                - "message" and "summary" fields: 1-2 short sentences, plain and learner-friendly, no jargon.
                - Never infer or mention identity, age, location, gender, health, or any personal detail not present in the data.
                - "disclaimer" must always read exactly: "This prediction is an estimate, not a guarantee."

                JSON schema:
                {
                  "estimatedCompletionDate": "YYYY-MM-DD",
                  "estimatedDaysRemaining": 0,
                  "confidence": "LOW|MEDIUM|HIGH",
                  "paceTrend": {"level": "SLOWING|STEADY|IMPROVING|UNKNOWN", "message": "short learner-friendly explanation"},
                  "consistencyRisk": {"level": "LOW|MEDIUM|HIGH|UNKNOWN", "message": "short learner-friendly explanation"},
                  "recommendedDailyTarget": {"ayahsPerDay": 1, "message": "short realistic recommendation"},
                  "summary": "short summary",
                  "disclaimer": "This prediction is an estimate, not a guarantee."
                }

                Progress data:
                %s
                """.formatted(today, today, progressJson);
        } catch (Exception ex) {
            throw new PredictionUnavailableException("Could not prepare prediction prompt.", ex);
        }
    }

    private record SanitizedPredictionPrompt(
            PlanPrompt plan,
            ProgressPredictionInput.ProgressSnapshot progress,
            ProgressPredictionInput.PaceSnapshot pace,
            ProgressPredictionInput.StreakSnapshot streak,
            List<ProgressPredictionInput.CompletedSessionSnapshot> recentCompletedSessions,
            List<LocalDate> recentActivityDates
    ) {
        static SanitizedPredictionPrompt from(ProgressPredictionInput input) {
            return new SanitizedPredictionPrompt(
                    PlanPrompt.from(input.plan()),
                    input.progress(),
                    input.pace(),
                    input.streak(),
                    input.recentCompletedSessions(),
                    input.recentActivityDates()
            );
        }
    }

    private record PlanPrompt(
            String status,
            String direction,
            int ayahsPerBlock,
            int blocksPerSession,
            ProgressPredictionInput.AyahReference currentPosition,
            long ayahStatesVersion,
            String createdAt
    ) {
        static PlanPrompt from(ProgressPredictionInput.PlanSnapshot plan) {
            return new PlanPrompt(
                    plan.status().name(),
                    plan.direction().name(),
                    plan.ayahsPerBlock(),
                    plan.blocksPerSession(),
                    plan.currentPosition(),
                    plan.ayahStatesVersion(),
                    plan.createdAt().toString()
            );
        }
    }
}
