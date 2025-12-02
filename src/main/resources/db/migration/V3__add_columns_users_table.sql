ALTER TABLE users
    ADD first_name TEXT NOT NULL,
    ADD last_name TEXT,
    ADD created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ADD avatar_url TEXT,
    ADD auth0_id TEXT;