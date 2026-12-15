-- The letter text as the AI read it: extracted from the photo or PDF, with names, identity
-- codes and addresses already removed by Presidio. Reply drafts are written from it, so a
-- draft no longer needs the original upload, which the S3 bucket's lifecycle rule deletes.
-- Rows decoded before this column existed stay NULL; their drafts fall back to the saved
-- explanation. Deleted with the decode result when the letter or the account is deleted.
ALTER TABLE decode_results ADD COLUMN redacted_text TEXT;
