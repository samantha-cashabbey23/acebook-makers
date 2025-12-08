CREATE TABLE chats (
    id SERIAL PRIMARY KEY,
    name TEXT
);

CREATE TABLE messages (
    id SERIAL PRIMARY KEY,
    sender_id INTEGER REFERENCES users,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    chat_id INTEGER REFERENCES chats,
    content TEXT
);

CREATE TABLE chat_members (
    chat_id INTEGER REFERENCES chats,
    member_id INTEGER REFERENCES users
);
