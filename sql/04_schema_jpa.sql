-- Schéma cible pour TP AIR #2 (JPA / Hibernate)
-- Optionnel si vous utilisez hibernate.hbm2ddl.auto=update (Hibernate crée/met à jour les tables).
-- Exécuter ce script si vous préférez créer les tables à la main (après 01 et 02 ou sur une base vide).

-- Table utilisateur (nom "app_user" car "user" est réservé en PostgreSQL)
CREATE TABLE IF NOT EXISTS app_user (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(255) NOT NULL UNIQUE,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Table catégorie
CREATE TABLE IF NOT EXISTS category (
    id     BIGSERIAL PRIMARY KEY,
    label  VARCHAR(255) NOT NULL UNIQUE
);

-- Table annonce (avec statut et relations)
-- Si la table annonce existe déjà (TP #1), faire des ALTER pour ajouter les colonnes.
CREATE TABLE IF NOT EXISTS annonce (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(64) NOT NULL,
    description VARCHAR(256),
    adress      VARCHAR(64),
    mail        VARCHAR(64),
    date        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status      VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    author_id   BIGINT NOT NULL REFERENCES app_user(id),
    category_id BIGINT REFERENCES category(id)
);

CREATE INDEX IF NOT EXISTS idx_annonce_author ON annonce(author_id);
CREATE INDEX IF NOT EXISTS idx_annonce_category ON annonce(category_id);
CREATE INDEX IF NOT EXISTS idx_annonce_status ON annonce(status);
