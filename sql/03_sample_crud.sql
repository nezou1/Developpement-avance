-- Exercice 4 : INSERT, UPDATE, DELETE sur la table annonce
-- Exécuter connecté à la base MasterAnnonce

-- INSERT : insérer des annonces
INSERT INTO annonce (title, description, adress, mail)
VALUES ('Vélo à vendre', 'Vélo course en bon état', 'Paris 18e', 'contact@exemple.fr');

INSERT INTO annonce (title, description, adress, mail)
VALUES ('Appartement T2', 'Location T2 proche métro', 'Montreuil', 'locataire@exemple.fr');

-- UPDATE : modifier une annonce (ex. celle avec id = 1)
UPDATE annonce SET title = 'Vélo course à vendre', description = 'Vélo course très bon état'
WHERE id = 1;

-- DELETE : supprimer une annonce (ex. id = 2)
-- DELETE FROM annonce WHERE id = 2;
