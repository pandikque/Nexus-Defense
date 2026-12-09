CREATE DATABASE IF NOT EXISTS nexus_defense
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE nexus_defense;

CREATE TABLE IF NOT EXISTS players (
    player_id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    credits INT NOT NULL DEFAULT 500,
    PRIMARY KEY (player_id),
    UNIQUE KEY uq_players_username (username)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS scores (
    score_id INT NOT NULL AUTO_INCREMENT,
    player_id INT NOT NULL,
    score INT NOT NULL DEFAULT 0,
    wave_reached INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (score_id),
    KEY idx_scores_player_id (player_id),
    CONSTRAINT fk_scores_players
        FOREIGN KEY (player_id) REFERENCES players(player_id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- Data contoh opsional untuk pengujian login.
INSERT INTO players (username, credits)
VALUES ('PlayerTest', 500)
ON DUPLICATE KEY UPDATE username = VALUES(username);
