CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(20) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    nickname VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    UNIQUE KEY uk_sys_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS game_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    score INT NOT NULL,
    duration_seconds INT NOT NULL,
    food_count INT NOT NULL,
    started_at DATETIME NOT NULL,
    ended_at DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_game_record_user FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    KEY idx_game_record_user_created (user_id, created_at),
    KEY idx_game_record_user_score (user_id, score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
