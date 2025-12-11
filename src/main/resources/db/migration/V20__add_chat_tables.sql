CREATE TABLE chats (
    id BIGSERIAL PRIMARY KEY,
    member_1 BIGINT REFERENCES users,
    member_2 BIGINT REFERENCES users
);

CREATE TABLE messages (
    id BIGSERIAL PRIMARY KEY,
    sender_id BIGINT REFERENCES users,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    chat_id BIGINT REFERENCES chats,
    content TEXT
);
