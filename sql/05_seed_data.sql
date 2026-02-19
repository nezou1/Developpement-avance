-- Données optionnelles pour tester l'application (un utilisateur + catégories).
-- Exécuter après 04_schema_jpa.sql (ou après que Hibernate ait créé les tables).
-- Connexion : username = admin, password = admin (ou root / root)

INSERT INTO app_user (username, email, password, created_at)
VALUES ('admin', 'admin@masterannonce.fr', 'admin', CURRENT_TIMESTAMP),
       ('root', 'root@masterannonce.fr', 'root', CURRENT_TIMESTAMP)
ON CONFLICT (username) DO NOTHING;

INSERT INTO category (label) VALUES ('Véhicules'), ('Immobilier'), ('Emploi'), ('Loisirs'), ('Autres')
ON CONFLICT (label) DO NOTHING;
