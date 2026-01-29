-- Exercice 4 : Créer la base de données MasterAnnonce
-- Exécuter ce script connecté à PostgreSQL (base par défaut postgres ou template1)
-- Exemple : psql -U postgres -f 01_create_database.sql

CREATE DATABASE "MasterAnnonce"
    WITH ENCODING = 'UTF8'
    OWNER = postgres;

-- Puis se connecter à la base MasterAnnonce pour exécuter 02_create_table.sql
