CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS prizes (
    id VARCHAR(36) PRIMARY KEY,
    award_year VARCHAR(10) NOT NULL,
    category VARCHAR(100) NOT NULL,
    full_name TEXT,
    motivation TEXT,
    detail_link TEXT
);

CREATE TABLE IF NOT EXISTS laureates (
    id VARCHAR(36) PRIMARY KEY,
    prize_id VARCHAR(36) NOT NULL REFERENCES prizes(id) ON DELETE CASCADE,
    full_name VARCHAR(500) NOT NULL,
    portion VARCHAR(50),
    motivation TEXT,
    portrait_url TEXT
);

CREATE TABLE IF NOT EXISTS user_prizes (
    user_id VARCHAR(36) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    prize_id VARCHAR(36) NOT NULL REFERENCES prizes(id) ON DELETE CASCADE,
    added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, prize_id)
);

CREATE INDEX IF NOT EXISTS idx_prizes_year_category ON prizes(award_year, category);
CREATE INDEX IF NOT EXISTS idx_laureates_prize_id ON laureates(prize_id);
CREATE INDEX IF NOT EXISTS idx_user_prizes_user_id ON user_prizes(user_id);
