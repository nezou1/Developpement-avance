# MasterAnnonce – TP AIR #1 & #2

## TP AIR #2 – Modernisation JPA / Hibernate

### Architecture

L'application est structurée en **couches** :

- **Web** : Servlets (AnnonceList, AnnonceAdd, AnnonceUpdate, AnnonceDelete, AnnonceDetail, AnnoncePublish, AnnonceArchive, Login, Logout), JSP, filtre d’authentification (`AuthFilter`).
- **Service** : `AnnonceService` — logique métier et **gestion des transactions** (aucune transaction ouverte dans les Servlets).
- **Persistence** : Repositories JPA (JPQL uniquement, pas de JDBC) — `AnnonceRepository`, `UserRepository`, `CategoryRepository` — et `JpaUtil` pour l'`EntityManager`.

Modèle de données :

- **User** : id, username (unique), email (unique), password, createdAt.
- **Category** : id, label (unique).
- **Annonce** : id, title (64), description (256), adress, mail, date, status (DRAFT / PUBLISHED / ARCHIVED), author → User, category → Category.

### Prérequis

- Java 11+, Maven, Tomcat (Jakarta EE 10 / Servlet 6), PostgreSQL.
- Base `MasterAnnonce` créée (`sql/01_create_database.sql`). Les tables peuvent être créées par Hibernate (`hibernate.hbm2ddl.auto=update` dans `persistence.xml`) ou via `sql/04_schema_jpa.sql`.

### Démarrage

1. Créer la base : `psql -U postgres -f sql/01_create_database.sql`
2. Adapter si besoin dans `src/main/resources/META-INF/persistence.xml` : `jdbc.url`, `jdbc.user`, `jdbc.password`.
3. Les tables sont créées par Hibernate (`hibernate.hbm2ddl.auto=update`) ou via `sql/04_schema_jpa.sql`. Pour disposer d’un utilisateur et de catégories de test, exécuter optionnellement `sql/05_seed_data.sql` (connexion possible avec `admin` / `admin`).
4. Construire : `./mvnw clean package`
5. Déployer le WAR dans Tomcat.
6. Ouvrir `http://localhost:8080/tp1_DevAv/` → accueil ; les URLs protégées redirigent vers `/login`. Se connecter avec un utilisateur présent en base (ex. après exécution de `05_seed_data.sql`).

### Fonctionnalités

- **Authentification** : login (session), filtre de sécurité, déconnexion.
- **Annonces** : liste paginée avec recherche par mot-clé, filtre par catégorie et statut ; création (brouillon), modification, détail ; actions Publier / Archiver selon le statut ; suppression.
- **Validation** : Bean Validation sur les entités ; messages d’erreur affichés dans les JSP ; conservation des valeurs en cas d’erreur.

### Problèmes rencontrés et solutions

1. **LazyInitializationException** : en affichant une annonce (liste ou détail), accéder à `author` ou `category` hors transaction provoquait une erreur. **Solution** : utiliser des requêtes JPQL avec `LEFT JOIN FETCH a.author` et `LEFT JOIN FETCH a.category` (et `findByIdWithAuthorAndCategory`) pour charger les associations dans la même transaction.
2. **Entités détachées** : lors de la création d’une annonce, l’auteur (User) venant de la session est détaché. **Solution** : dans la couche service, avant `persist`/`merge`, réattacher l’auteur et la catégorie via `em.find(User.class, id)` (et idem pour Category) pour que JPA utilise des entités gérées.
3. **Nom de table `user`** : réservé en PostgreSQL. **Solution** : mapper l’entité User sur la table `app_user` avec `@Table(name = "app_user")`.
4. **Pagination avec filtres** : conserver keyword, categoryId et status dans les liens « Précédent / Suivant ». **Solution** : réinjecter ces paramètres dans l’URL de pagination dans la JSP.

### Livrables

- Projet Maven complet.
- README (architecture, problèmes/solutions).
- Scripts SQL : `01_create_database.sql`, `02_create_table.sql`, `04_schema_jpa.sql`, `05_seed_data.sql` (optionnel).
- Tests automatisés : optionnel (bonus TP).

---

## TP AIR #1 – Rappel

### Exercices 1–4

- Environnement : Tomcat, Maven, PostgreSQL.
- Hello World (Servlet & JSP), passage de paramètre, connexion BDD (JDBC puis remplacé par JPA en TP #2).
- Test BDD : `/test-db` utilise désormais JPA (nombre d’annonces).

### Exercice 5 (CRUD annonces)

- Refactorisé en TP #2 : couche Service + JPA, login, pagination, statuts, catégories, détail, Publier/Archiver.

---

## Lancer l’application

1. `./mvnw clean package`
2. Déployer `target/tp1_DevAv.war` dans Tomcat.
3. Accès : `http://localhost:8080/tp1_DevAv/`. Pour se connecter, créer au moins un utilisateur en base (ex. exécuter `sql/05_seed_data.sql` pour des données de test).
