-- Users
CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    phone       VARCHAR(20)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    email       VARCHAR(255),
    birth_date  VARCHAR(20),
    address     VARCHAR(500),
    profile_image VARCHAR(500),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Schedules
CREATE TYPE schedule_type AS ENUM ('DAILY', 'PERIOD', 'RECURRING', 'SPECIAL');
CREATE TYPE recurring_type AS ENUM ('WEEKLY', 'MONTHLY', 'YEARLY');

CREATE TABLE schedules (
    id                BIGSERIAL PRIMARY KEY,
    title             VARCHAR(255) NOT NULL,
    description       TEXT,
    type              schedule_type NOT NULL,
    start_date        VARCHAR(20)  NOT NULL,
    end_date          VARCHAR(20),
    start_time        VARCHAR(10),
    end_time          VARCHAR(10),
    recurring_type    recurring_type,
    recurring_end_date VARCHAR(20),
    location          VARCHAR(500),
    color             VARCHAR(20),
    progress          INT CHECK (progress >= 0 AND progress <= 100),
    created_by_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at        TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Schedule Participants (many-to-many)
CREATE TABLE schedule_participants (
    schedule_id BIGINT NOT NULL REFERENCES schedules(id) ON DELETE CASCADE,
    user_id     BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    PRIMARY KEY (schedule_id, user_id)
);

-- Chat Rooms (1:1 with schedule)
CREATE TABLE chat_rooms (
    id          BIGSERIAL PRIMARY KEY,
    schedule_id BIGINT NOT NULL UNIQUE REFERENCES schedules(id) ON DELETE CASCADE,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Chat Messages
CREATE TYPE message_type AS ENUM ('TEXT', 'FILE', 'IMAGE', 'PROGRESS');

CREATE TABLE chat_messages (
    id           BIGSERIAL PRIMARY KEY,
    chat_room_id BIGINT NOT NULL REFERENCES chat_rooms(id) ON DELETE CASCADE,
    sender_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content      TEXT NOT NULL,
    message_type message_type NOT NULL DEFAULT 'TEXT',
    file_url     VARCHAR(1000),
    file_name    VARCHAR(500),
    progress     INT,
    created_at   TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Friends
CREATE TABLE friends (
    id             BIGSERIAL PRIMARY KEY,
    user_id        BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    friend_user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    nickname       VARCHAR(100),
    added_at       TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, friend_user_id)
);

-- Payment Info
CREATE TABLE payment_infos (
    id           BIGSERIAL PRIMARY KEY,
    user_id      BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    card_company VARCHAR(100) NOT NULL,
    card_number  VARCHAR(20)  NOT NULL,
    card_holder  VARCHAR(100) NOT NULL
);

-- Indexes
CREATE INDEX idx_schedules_created_by ON schedules(created_by_id);
CREATE INDEX idx_schedules_start_date ON schedules(start_date);
CREATE INDEX idx_schedule_participants_user ON schedule_participants(user_id);
CREATE INDEX idx_chat_messages_room ON chat_messages(chat_room_id, created_at DESC);
CREATE INDEX idx_friends_user ON friends(user_id);
