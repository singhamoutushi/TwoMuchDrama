CREATE DATABASE IF NOT EXISTS twomuchdrama
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE twomuchdrama;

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

INSERT INTO titles (title, korean_title, english_title, content_type, genre, release_year, description, total_episodes, runtime) VALUES
('Lovely Runner', '선재 업고 튀어', 'Lovely Runner', 'DRAMA', 'Romance', 2024, 'A devoted fan travels back to her school days to save the singer whose music once saved her, and finds that changing the past also changes her own heart.', 16, NULL),
('Crash Landing on You', '사랑의 불시착', 'Crash Landing on You', 'DRAMA', 'Romance', 2019, 'A South Korean heiress paraglides into North Korea by accident and is hidden by an army captain who slowly falls for her.', 16, NULL),
('Goblin', '쓸쓸하고 찬란하神 - 도깨비', 'Guardian: The Lonely and Great God', 'DRAMA', 'Fantasy', 2016, 'An immortal goblin searching for the bride who can end his long life shares a house with a grim reaper and meets a cheerful high-school student.', 16, NULL),
('Reply 1988', '응답하라 1988', 'Reply 1988', 'DRAMA', 'Family', 2015, 'Five families on one Seoul alley in 1988 share meals, worries and first loves in a warm, nostalgic coming-of-age story.', 20, NULL),
('Extraordinary Attorney Woo', '이상한 변호사 우영우', 'Extraordinary Attorney Woo', 'DRAMA', 'Legal', 2022, 'A brilliant rookie lawyer on the autism spectrum takes on unusual cases at a major law firm, seeing what others miss.', 16, NULL),
('Queen of Tears', '눈물의 여왕', 'Queen of Tears', 'DRAMA', 'Romance', 2024, 'The queen of a department-store empire and her small-town husband face a crumbling marriage until a crisis forces them to rediscover each other.', 16, NULL),
('Hospital Playlist', '슬기로운 의사생활', 'Hospital Playlist', 'DRAMA', 'Medical', 2020, 'Five doctors who have been friends since medical school balance life-and-death work with a weekly band practice.', 12, NULL),
('My Mister', '나의 아저씨', 'My Mister', 'DRAMA', 'Melodrama', 2018, 'A weary engineer in his forties and a young woman carrying heavy debts slowly heal each other through quiet kindness.', 16, NULL),
('Squid Game', '오징어 게임', 'Squid Game', 'DRAMA', 'Thriller', 2021, 'Hundreds of people in desperate debt compete in deadly versions of childhood games for an enormous cash prize.', 9, NULL),
('Twenty-Five Twenty-One', '스물다섯 스물하나', 'Twenty-Five Twenty-One', 'DRAMA', 'Coming-of-Age', 2022, 'A teenage fencer and a young man whose family lost everything chase their dreams during the late-1990s financial crisis.', 16, NULL),
('Itaewon Class', '이태원 클라쓰', 'Itaewon Class', 'DRAMA', 'Drama', 2020, 'An ex-convict opens a small bar in Itaewon and builds it into a business to take on the food giant that ruined his family.', 16, NULL),
('Vincenzo', '빈센조', 'Vincenzo', 'DRAMA', 'Crime', 2021, 'A Korean-Italian mafia lawyer returns to Seoul for hidden gold and ends up fighting a corrupt conglomerate his own way.', 20, NULL),
('The Glory', '더 글로리', 'The Glory', 'DRAMA', 'Thriller', 2022, 'Years after brutal school bullying, a woman carefully executes a plan of revenge against everyone who hurt her.', 16, NULL),
('Moving', '무빙', 'Moving', 'DRAMA', 'Action', 2023, 'Teenagers who hide superhuman abilities and their parents, once secret agents, are pulled into a dangerous conspiracy.', 20, NULL),
('Signal', '시그널', 'Signal', 'DRAMA', 'Mystery', 2016, 'A detective in the present and one in the past connect through a mysterious walkie-talkie to solve cold cases.', 16, NULL),
('Business Proposal', '사내맞선', 'Business Proposal', 'DRAMA', 'Romantic Comedy', 2022, 'A woman goes on a blind date in her friend''s place, only to discover the man is her company''s new CEO.', 12, NULL),
('Mr. Sunshine', '미스터 션샤인', 'Mr. Sunshine', 'DRAMA', 'Historical', 2018, 'A US Marine officer born in Joseon returns to his homeland at the turn of the 20th century and meets a noblewoman secretly fighting for independence.', 24, NULL),
('When the Camellia Blooms', '동백꽃 필 무렵', 'When the Camellia Blooms', 'DRAMA', 'Romantic Comedy', 2019, 'A single mother running a bar in a small town is pursued by a straightforward local policeman while a serial killer lurks nearby.', 20, NULL),
('Kingdom', '킹덤', 'Kingdom', 'DRAMA', 'Historical', 2019, 'A crown prince in the Joseon era investigates a mysterious plague that turns the dead into ravenous monsters.', 6, NULL),
('Hometown Cha-Cha-Cha', '갯마을 차차차', 'Hometown Cha-Cha-Cha', 'DRAMA', 'Romantic Comedy', 2021, 'A city dentist opens a clinic in a seaside village and clashes, then falls, for the local jack-of-all-trades.', 16, NULL),
('Our Beloved Summer', '그 해 우리는', 'Our Beloved Summer', 'DRAMA', 'Romance', 2021, 'Former high-school sweethearts are forced back together when the documentary they filmed as teens becomes a hit.', 16, NULL),
('Move to Heaven', '무브 투 헤븐', 'Move to Heaven', 'DRAMA', 'Drama', 2021, 'A young man with Asperger''s syndrome and his ex-convict uncle clean the homes of the deceased and tell their untold stories.', 10, NULL),
('When Life Gives You Tangerines', '폭싹 속았수다', 'When Life Gives You Tangerines', 'DRAMA', 'Family', 2025, 'A lifelong love story on Jeju Island, following a spirited girl and the steadfast boy who stands by her through every season.', 16, NULL),
('Strong Woman Do Bong Soon', '힘쎈여자 도봉순', 'Strong Woman Do Bong-soon', 'DRAMA', 'Romantic Comedy', 2017, 'A petite woman born with superhuman strength becomes the bodyguard of a quirky gaming-company CEO.', 16, NULL),
('Parasite', '기생충', 'Parasite', 'MOVIE', 'Thriller', 2019, 'A poor family schemes its way into working for a wealthy household, until a hidden secret turns the plan upside down.', NULL, 132),
('Train to Busan', '부산행', 'Train to Busan', 'MOVIE', 'Horror', 2016, 'Passengers on a high-speed train fight to survive as a zombie outbreak spreads across Korea.', NULL, 118),
('Oldboy', '올드보이', 'Oldboy', 'MOVIE', 'Thriller', 2003, 'A man imprisoned in a room for fifteen years without explanation is suddenly released and given five days to find his captor.', NULL, 120),
('The Handmaiden', '아가씨', 'The Handmaiden', 'MOVIE', 'Thriller', 2016, 'In 1930s colonial Korea, a con man and a pickpocket plot to defraud a Japanese heiress, but loyalties shift.', NULL, 145),
('Decision to Leave', '헤어질 결심', 'Decision to Leave', 'MOVIE', 'Mystery', 2022, 'A detective investigating a mountain death becomes dangerously drawn to the dead man''s enigmatic widow.', NULL, 138),
('Burning', '버닝', 'Burning', 'MOVIE', 'Mystery', 2018, 'A young delivery worker reconnects with a childhood acquaintance, then grows suspicious of her wealthy new friend.', NULL, 148),
('Memories of Murder', '살인의 추억', 'Memories of Murder', 'MOVIE', 'Crime', 2003, 'Two detectives with very different methods hunt for a serial killer in a rural province in 1986.', NULL, 132),
('Exhuma', '파묘', 'Exhuma', 'MOVIE', 'Horror', 2024, 'A shaman, a geomancer and an undertaker relocate an ancestral grave and unearth something that should have stayed buried.', NULL, 134),
('Miracle in Cell No. 7', '7번방의 선물', 'Miracle in Cell No. 7', 'MOVIE', 'Family', 2013, 'A wrongly convicted father with an intellectual disability and his cellmates sneak his young daughter into prison.', NULL, 127),
('The Wailing', '곡성', 'The Wailing', 'MOVIE', 'Horror', 2016, 'A village policeman investigates a string of violent deaths after a mysterious stranger arrives in the mountains.', NULL, 156),
('Little Forest', '리틀 포레스트', 'Little Forest', 'MOVIE', 'Slice of Life', 2018, 'A young woman leaves the city for her childhood home in the countryside and finds peace through seasonal cooking.', NULL, 103),
('12.12: The Day', '서울의 봄', '12.12: The Day', 'MOVIE', 'Historical', 2023, 'A tense dramatisation of the nine hours of the 1979 military coup in Seoul and the few who tried to stop it.', NULL, 141),
('Space Sweepers', '승리호', 'Space Sweepers', 'MOVIE', 'Sci-Fi', 2021, 'In 2092 the crew of a space-debris collection ship discovers a humanoid robot wanted for being a weapon of mass destruction.', NULL, 136),
('The Man from Nowhere', '아저씨', 'The Man from Nowhere', 'MOVIE', 'Action', 2010, 'A quiet pawnshop owner with a hidden past tears through a criminal ring to rescue the little girl next door.', NULL, 119),
('Broker', '브로커', 'Broker', 'MOVIE', 'Drama', 2022, 'Two men who sell abandoned babies to adoptive families set off on a road trip with a young mother and her son.', NULL, 129),
('Along with the Gods: The Two Worlds', '신과함께-죄와 벌', 'Along with the Gods: The Two Worlds', 'MOVIE', 'Fantasy', 2017, 'A firefighter who died a hero is guided through seven trials in the afterlife by three guardians.', NULL, 139);
