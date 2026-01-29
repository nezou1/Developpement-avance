-- Exercice 4 : Créer la table annonce dans la base MasterAnnonce
-- Exécuter ce script connecté à la base MasterAnnonce

CREATE TABLE annonce (
    id          SERIAL PRIMARY KEY,
    title       VARCHAR(64) NOT NULL,
    description VARCHAR(256),
    adress      VARCHAR(64),
    mail        VARCHAR(64),
    date        TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
