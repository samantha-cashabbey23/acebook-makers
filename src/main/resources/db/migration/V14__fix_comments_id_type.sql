ALTER TABLE comments DROP CONSTRAINT comments_post_id_fkey;

ALTER TABLE comments ALTER COLUMN id TYPE BIGINT;
ALTER TABLE comments ALTER COLUMN user_id TYPE BIGINT;
ALTER TABLE comments ALTER COLUMN post_id TYPE BIGINT;

ALTER TABLE comments
    ADD CONSTRAINT comments_post_id_fkey
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;