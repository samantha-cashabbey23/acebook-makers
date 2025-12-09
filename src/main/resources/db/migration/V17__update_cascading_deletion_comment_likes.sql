ALTER TABLE comment_likes DROP CONSTRAINT comment_likes_comment_id_fkey;
ALTER TABLE comment_likes
    ADD CONSTRAINT comment_likes_comment_id_fkey
        FOREIGN KEY (comment_id)
            REFERENCES comments(id)
            ON DELETE CASCADE;

ALTER TABLE comment_likes DROP CONSTRAINT comment_likes_user_id_fkey;
ALTER TABLE comment_likes
    ADD CONSTRAINT comment_likes_user_id_fkey
        FOREIGN KEY (user_id)
            REFERENCES users(id)
            ON DELETE CASCADE;