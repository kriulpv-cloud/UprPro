-- ============================================================
-- DeTask — Инициализация базы данных PostgreSQL
-- ============================================================

-- Таблица статусов задач
CREATE TABLE IF NOT EXISTS status (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- Таблица команд
CREATE TABLE IF NOT EXISTS team (
    id   SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE
);

-- Таблица участников
CREATE TABLE IF NOT EXISTS member (
    id       SERIAL PRIMARY KEY,
    name     VARCHAR(200),
    email    VARCHAR(200) NOT NULL UNIQUE,
    role     VARCHAR(100) NOT NULL,
    team_id  INTEGER REFERENCES team(id) ON DELETE CASCADE,
    password VARCHAR(200)
);

-- Таблица задач
CREATE TABLE IF NOT EXISTS task (
    id            SERIAL PRIMARY KEY,
    name          VARCHAR(300) NOT NULL,
    description   TEXT,
    creation_date DATE NOT NULL,
    end_date      DATE,
    assigner      VARCHAR(200),
    status_id     INTEGER REFERENCES status(id),
    team_id       INTEGER REFERENCES team(id) ON DELETE CASCADE
);

-- Таблица отчётов
CREATE TABLE IF NOT EXISTS report (
    id            SERIAL PRIMARY KEY,
    team_id       INTEGER REFERENCES team(id) ON DELETE CASCADE,
    sprint        VARCHAR(100),
    member_email  VARCHAR(200),
    resolved_task INTEGER DEFAULT 0,
    in_progress   INTEGER DEFAULT 0
);

-- ============================================================
-- Заполнение стандартных статусов
-- ============================================================
INSERT INTO status (name) VALUES
    ('Создано'),
    ('В работе'),
    ('Выполнено'),
    ('Требует анализа'),
    ('На проверке'),
    ('Отложено')
ON CONFLICT (name) DO NOTHING;
