CREATE TABLE IF NOT EXISTS user_profile (
    id INTEGER PRIMARY KEY,
    username TEXT NOT NULL,
    total_points INTEGER NOT NULL DEFAULT 0,
    level INTEGER NOT NULL DEFAULT 1,
    survival_points INTEGER NOT NULL DEFAULT 0,
    total_usage_seconds INTEGER NOT NULL DEFAULT 0,
    first_use_at TEXT NOT NULL,
    created_at TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS task (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT,
    points INTEGER NOT NULL,
    status INTEGER NOT NULL DEFAULT 0,
    stage_key TEXT NOT NULL,
    stage_name TEXT NOT NULL,
    created_at TEXT NOT NULL,
    completed_at TEXT
);
