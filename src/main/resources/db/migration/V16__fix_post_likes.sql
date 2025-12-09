ALTER TABLE post_likes
    ALTER COLUMN post_id TYPE BIGINT;

ALTER TABLE post_likes
    ALTER COLUMN user_id TYPE BIGINT;

ALTER TABLE post_likes
    ADD COLUMN id BIGSERIAL PRIMARY KEY;

ALTER TABLE post_likes
    ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE post_likes
    ADD CONSTRAINT post_likes_user_post_unique UNIQUE(user_id, post_id);