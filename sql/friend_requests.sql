-- Lab 7: friend requests. Run after schema.sql (the table references users). Safe to run more than once.

CREATE TABLE IF NOT EXISTS friend_requests (
    id      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    from_id BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    to_id   BIGINT    NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    status  VARCHAR   NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    date    TIMESTAMP NOT NULL,
    CHECK (from_id <> to_id)
);

-- "the requests received by user X": the query of the requests window
CREATE INDEX IF NOT EXISTS idx_friend_requests_to_id ON friend_requests (to_id);
