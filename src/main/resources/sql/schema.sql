CREATE TABLE IF NOT EXISTS users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    username      VARCHAR(30)  NOT NULL,
    email         VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS titles (
    title_id       INT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(200) NOT NULL,
    korean_title   VARCHAR(200),
    english_title  VARCHAR(200) NOT NULL,
    content_type   ENUM('DRAMA','MOVIE') NOT NULL,
    genre          VARCHAR(100) NOT NULL,
    release_year   SMALLINT     NOT NULL,
    description    TEXT,
    total_episodes INT          NULL,
    runtime        INT          NULL,
    poster_path    VARCHAR(500) NULL,
    poster_url     VARCHAR(600) NULL,
    source         VARCHAR(20)  NOT NULL DEFAULT 'LOCAL',
    external_id    VARCHAR(255) NULL,
    popularity     INT          NOT NULL DEFAULT 0,
    genres         VARCHAR(200) NULL,
    details_loaded TINYINT(1)   NOT NULL DEFAULT 1,
    created_by     INT          NULL,
    CONSTRAINT fk_titles_user FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_titles_year CHECK (release_year BETWEEN 1950 AND 2100),
    CONSTRAINT chk_titles_episodes CHECK (total_episodes IS NULL OR total_episodes > 0),
    CONSTRAINT chk_titles_runtime CHECK (runtime IS NULL OR runtime > 0),
    CONSTRAINT uq_titles_source_external UNIQUE (source, external_id),
    INDEX idx_titles_english (english_title),
    INDEX idx_titles_type (content_type),
    INDEX idx_titles_popularity (popularity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS watchlist (
    watchlist_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    title_id     INT NOT NULL,
    status       ENUM('WATCHING','COMPLETED','PLAN_TO_WATCH','ON_HOLD','DROPPED') NOT NULL DEFAULT 'PLAN_TO_WATCH',
    date_added   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_watchlist_user  FOREIGN KEY (user_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    CONSTRAINT fk_watchlist_title FOREIGN KEY (title_id) REFERENCES titles(title_id) ON DELETE CASCADE,
    CONSTRAINT uq_watchlist_user_title UNIQUE (user_id, title_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS episode_progress (
    progress_id      INT AUTO_INCREMENT PRIMARY KEY,
    user_id          INT NOT NULL,
    title_id         INT NOT NULL,
    watched_episodes INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_progress_user  FOREIGN KEY (user_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    CONSTRAINT fk_progress_title FOREIGN KEY (title_id) REFERENCES titles(title_id) ON DELETE CASCADE,
    CONSTRAINT uq_progress_user_title UNIQUE (user_id, title_id),
    CONSTRAINT chk_progress_nonneg CHECK (watched_episodes >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS ratings (
    rating_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id   INT NOT NULL,
    title_id  INT NOT NULL,
    rating    TINYINT NOT NULL,
    CONSTRAINT fk_ratings_user  FOREIGN KEY (user_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    CONSTRAINT fk_ratings_title FOREIGN KEY (title_id) REFERENCES titles(title_id) ON DELETE CASCADE,
    CONSTRAINT uq_ratings_user_title UNIQUE (user_id, title_id),
    CONSTRAINT chk_ratings_range CHECK (rating BETWEEN 1 AND 10)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS reviews (
    review_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT  NOT NULL,
    title_id    INT  NOT NULL,
    review_text TEXT NOT NULL,
    review_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reviews_user  FOREIGN KEY (user_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    CONSTRAINT fk_reviews_title FOREIGN KEY (title_id) REFERENCES titles(title_id) ON DELETE CASCADE,
    CONSTRAINT uq_reviews_user_title UNIQUE (user_id, title_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS favorites (
    favorite_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    title_id    INT NOT NULL,
    CONSTRAINT fk_favorites_user  FOREIGN KEY (user_id)  REFERENCES users(user_id)   ON DELETE CASCADE,
    CONSTRAINT fk_favorites_title FOREIGN KEY (title_id) REFERENCES titles(title_id) ON DELETE CASCADE,
    CONSTRAINT uq_favorites_user_title UNIQUE (user_id, title_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS sync_state (
    source     VARCHAR(20)  PRIMARY KEY,
    last_page  INT          NOT NULL DEFAULT 0,
    item_count INT          NOT NULL DEFAULT 0,
    completed  TINYINT(1)   NOT NULL DEFAULT 0,
    last_run   DATETIME     NULL,
    message    VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
