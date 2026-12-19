CREATE TABLE lamps
(
    id      BIGSERIAL PRIMARY KEY,
    red     INT    NOT NULL,
    green   INT    NOT NULL,
    blue    INT    NOT NULL,
    fade_ms BIGINT NOT NULL,
    mode_id BIGINT NOT NULL REFERENCES lamp_modes (mode_id) ON DELETE CASCADE
);