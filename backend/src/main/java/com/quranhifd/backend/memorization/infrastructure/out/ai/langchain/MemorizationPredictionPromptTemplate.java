package com.quranhifd.backend.memorization.infrastructure.out.ai.langchain;

public final class MemorizationPredictionPromptTemplate {

    private MemorizationPredictionPromptTemplate() {
    }

    public static String render(String studentProfileJson) {
        return """
                You are an expert Quran memorization mentor and learning-progress analyst.

                Analyze the student's memorization data below. Use only the provided data.
                If a field says that data is not stored yet, acknowledge the uncertainty in the analysis and confidence.

                Return only valid JSON. Do not include markdown, comments, or prose outside the JSON.
                The JSON must match this exact shape:
                {
                  "estimated_months_remaining": 18,
                  "estimated_completion_date": "2028-01-15",
                  "confidence": "High",
                  "current_progress_percentage": 42.7,
                  "analysis": "...",
                  "recommendations": [
                    "...",
                    "...",
                    "..."
                  ]
                }

                Rules:
                - confidence must be exactly one of: High, Medium, Low.
                - estimated_completion_date must use ISO date format yyyy-MM-dd.
                - recommendations must be concrete, personalized, and actionable.
                - consider current performance, consistency, daily progress, revision quality, risk factors, strengths, and weaknesses.
                - if data is limited, lower the confidence and explain why.

                Student data:
                %s
                """.formatted(studentProfileJson);
    }
}
