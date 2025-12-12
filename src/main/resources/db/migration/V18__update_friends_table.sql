ALTER TABLE friends ADD COLUMN id BIGSERIAL PRIMARY KEY;

ALTER TABLE friends ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE friends ADD COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE friends ALTER COLUMN user_a TYPE BIGINT;
ALTER TABLE friends ALTER COLUMN user_b TYPE BIGINT;

ALTER TABLE friends ADD COLUMN initiator_id BIGINT NOT NULL REFERENCES users ON DELETE CASCADE;

ALTER TABLE friends ADD CONSTRAINT unique_friendship UNIQUE (user_a, user_b);

ALTER TABLE friends ADD CONSTRAINT check_user_order CHECK (user_a < user_b);

CREATE INDEX idx_friends_user_a ON friends(user_a);
CREATE INDEX idx_friends_user_b ON friends(user_b);
CREATE INDEX idx_friends_status ON friends(status);