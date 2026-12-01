-- "Report this answer": people flag a wrong, offensive or unsafe AI explanation or draft
-- (Google Play AI-Generated Content policy). No letter text is stored: only which
-- document, what kind of output, a reason and an optional short comment.
CREATE TABLE ai_feedback (
    id          UUID PRIMARY KEY,
    user_id     UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    -- Kept when the document is deleted, so reports can still be reviewed.
    document_id UUID         REFERENCES documents(id) ON DELETE SET NULL,
    target      VARCHAR(16)  NOT NULL,
    reason      VARCHAR(32)  NOT NULL,
    comment     VARCHAR(500),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_ai_feedback_created_at ON ai_feedback (created_at DESC);
