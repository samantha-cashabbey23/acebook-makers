ALTER TABLE friends
    ADD COLUMN IF NOT EXISTS id BIGSERIAL PRIMARY KEY;

ALTER TABLE friends
    ALTER COLUMN user_a TYPE BIGINT;

ALTER TABLE friends
    ALTER COLUMN user_b TYPE BIGINT;

ALTER TABLE friends
    ADD CONSTRAINT unique_friendship UNIQUE (user_a, user_b);

ALTER TABLE friends
    ADD CONSTRAINT no_self_friendship CHECK (user_a <> user_b);