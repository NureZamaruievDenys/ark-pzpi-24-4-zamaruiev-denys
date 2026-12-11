CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       full_name VARCHAR(255) NOT NULL,
                       role VARCHAR(32) NOT NULL,
                       timezone VARCHAR(64) NOT NULL DEFAULT 'Europe/Kyiv',
                       locale VARCHAR(10) NOT NULL DEFAULT 'uk',
                       is_active BOOLEAN NOT NULL DEFAULT TRUE,
                       created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE user_privacy_settings (
                                       user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
                                       llm_consent BOOLEAN NOT NULL DEFAULT FALSE,
                                       retention_days INTEGER NOT NULL DEFAULT 30,
                                       auto_delete_raw BOOLEAN NOT NULL DEFAULT FALSE,
                                       updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE devices (
                         id UUID PRIMARY KEY,
                         user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                         device_uid VARCHAR(128) NOT NULL UNIQUE,
                         device_name VARCHAR(128) NOT NULL,
                         firmware_version VARCHAR(32),
                         last_sync_at TIMESTAMPTZ
);

CREATE TABLE gesture_mappings (
                                  id UUID PRIMARY KEY,
                                  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                  gesture_type VARCHAR(32) NOT NULL,
                                  context_mode VARCHAR(32) NOT NULL,
                                  default_tag VARCHAR(64) NOT NULL,
                                  CONSTRAINT uq_user_gesture_context UNIQUE (user_id, gesture_type, context_mode)
);

CREATE TABLE user_llm_profiles (
                                   user_id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
                                   custom_instruction TEXT,
                                   summary_time TIME NOT NULL DEFAULT '22:00:00'
);

CREATE TABLE events (
                        id UUID PRIMARY KEY,
                        user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                        device_id UUID NOT NULL REFERENCES devices(id) ON DELETE CASCADE,
                        occurred_at TIMESTAMPTZ NOT NULL,
                        gesture_type VARCHAR(32) NOT NULL,
                        context_mode VARCHAR(32) NOT NULL,
                        imu_data JSONB,
                        suggested_tag VARCHAR(64),
                        confirmed_tag VARCHAR(64),
                        status VARCHAR(32) NOT NULL,
                        created_at TIMESTAMPTZ NOT NULL,
                        CONSTRAINT uq_device_occurred_at UNIQUE (device_id, occurred_at)
);

CREATE INDEX idx_events_user_occurred ON events(user_id, occurred_at);
CREATE INDEX idx_events_user_status ON events(user_id, status);

CREATE TABLE notes (
                       id UUID PRIMARY KEY,
                       user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                       event_id UUID REFERENCES events(id) ON DELETE SET NULL,
                       content_text TEXT NOT NULL,
                       source_type VARCHAR(32) NOT NULL,
                       sentiment VARCHAR(32) NOT NULL,
                       created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_notes_user_created ON notes(user_id, created_at);

CREATE TABLE daily_summaries (
                                 id UUID PRIMARY KEY,
                                 user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                 summary_date DATE NOT NULL,
                                 summary_text TEXT NOT NULL,
                                 overall_mood VARCHAR(64),
                                 generated_at TIMESTAMPTZ NOT NULL,
                                 CONSTRAINT uq_user_summary_date UNIQUE (user_id, summary_date)
);

CREATE TABLE reminder_drafts (
                                 id UUID PRIMARY KEY,
                                 user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                 summary_id UUID NOT NULL REFERENCES daily_summaries(id) ON DELETE CASCADE,
                                 title VARCHAR(255) NOT NULL,
                                 suggested_time TIMESTAMPTZ NOT NULL,
                                 status VARCHAR(32) NOT NULL
);