CREATE TABLE streak_activity_log (
    student_id UUID NOT NULL,
    activity_date DATE NOT NULL,
    PRIMARY KEY (student_id, activity_date)
);

CREATE INDEX idx_streak_activity_student_date ON streak_activity_log(student_id, activity_date);

-- Add check constraint for plan status to include ARCHIVED
ALTER TABLE memorization_plans ADD CONSTRAINT ck_plans_status CHECK (status IN ('IN_PROGRESS', 'COMPLETED', 'ARCHIVED'));
