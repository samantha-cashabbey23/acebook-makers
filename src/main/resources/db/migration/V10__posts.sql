-- Add columns only if they don't already exist
ALTER TABLE posts
    ADD COLUMN IF NOT EXISTS user_id BIGINT,
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;

-- Change content type (won't fail if already TEXT)
ALTER TABLE posts
    ALTER COLUMN content TYPE TEXT;

-- Add a foreign key only if it doesn't exist
DO $$
    BEGIN
        IF NOT EXISTS (
            SELECT 1
            FROM information_schema.table_constraints
            WHERE table_name='posts'
              AND constraint_name='fk_posts_user'
        ) THEN
            ALTER TABLE posts
                ADD CONSTRAINT fk_posts_user FOREIGN KEY (user_id) REFERENCES users (id);
        END IF;
    END
$$;

