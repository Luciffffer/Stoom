CREATE SCHEMA IF NOT EXISTS platform;

-- ShedLock table definition for tests
CREATE TABLE IF NOT EXISTS platform.shedlock (
    name VARCHAR(64) NOT NULL,
    lock_until TIMESTAMP NOT NULL,
    locked_at TIMESTAMP NOT NULL,
    locked_by VARCHAR(255) NOT NULL,
    PRIMARY KEY (name)
);
