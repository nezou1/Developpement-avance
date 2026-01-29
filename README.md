# TP AIR #1 – Développement Web Java EE

## Exercice 1 : Environnement de développement

### 1. Tomcat
- **Téléchargement** : https://tomcat.apache.org
- **Configuration** : décompresser, définir `CATALINA_HOME` si besoin.
- **Déploiement** : après `mvn package`, copier le fichier `target/tp1_DevAv.war` dans le répertoire `webapps/` de Tomcat.

### 2. Maven
- **Téléchargement** : https://maven.apache.org/download.cgi
- **Projet** : le projet utilise déjà Maven (voir `pom.xml`).
- **Commandes utiles** :
  - `./mvnw clean package` — construire le WAR
  - `./mvnw clean install` — construire et installer en repo local

### 3. PostgreSQL
- **Téléchargement** : https://www.postgresql.org/download/
- **Utilisation** : à partir de l’exercice 4 (base MasterAnnonce, table annonce).

---

## Exercice 2 : Hello World (Servlet & JSP)

- **JSP** : `index.jsp` affiche « Hello the world ».
- **Servlet** : `HelloServlet` mappée sur `/hello-servlet` affiche aussi « Hello the world ».
- Accès : page d’accueil `index.jsp` ou lien vers la servlet.

---

## Exercice 3 : Passage de paramètre (nom)

- **Formulaire** : sur `index.jsp`, un formulaire (méthode POST) permet de saisir votre nom (champ `nom`).
- **Servlet** : `HelloServlet` reçoit le paramètre en POST (`doPost`) ou en GET (`doGet` avec `?nom=...`) et affiche « Hello the World » suivi du nom.
- **Sécurité** : le nom est échappé en HTML pour éviter les XSS.

---

## Exercice 4 : Connexion à une base de données

### 1. Créer la base MasterAnnonce
- Exécuter `sql/01_create_database.sql` (connecté à PostgreSQL).
- Exemple : `psql -U postgres -f sql/01_create_database.sql`

### 2. Créer la table annonce
- Se connecter à la base `MasterAnnonce`, exécuter `sql/02_create_table.sql`.
- Colonnes : `id` (SERIAL PK), `title` (VARCHAR 64), `description` (256), `adress` (64), `mail` (64), `date` (TIMESTAMP).

### 3. INSERT, UPDATE, DELETE
- Exécuter `sql/03_sample_crud.sql` pour des exemples d’insertion, mise à jour et suppression.

### 4. Connexion Java
- **ConnectionDB.java** : singleton JDBC vers PostgreSQL (adapter `url`, `user`, `passwd` si besoin ; port par défaut 5432).
- **TestDbServlet** (`/test-db`) : teste la connexion et affiche le nombre d’annonces en base.
- Dépendance Maven : `postgresql` (JDBC driver).

---

## Exercice 5 : Application annonces (CRUD)

### Modèle et DAO
- **Annonce.java** : bean (id, title, description, adress, mail, date).
- **DAO.java** : classe abstraite avec `getConnection()`, `create`, `find`, `list`, `update`, `delete`.
- **AnnonceDAO.java** : implémentation CRUD pour la table `annonce`.

### Formulaire de saisie
- **AnnonceAdd.jsp** : formulaire (title, description, adress, mail), méthode POST vers `/AnnonceAdd`.
- **AnnonceAddServlet** : `doGet()` affiche le formulaire ; `doPost()` valide (champs obligatoires) et insère en base, puis redirige vers la liste.

### Liste des annonces
- **AnnonceListServlet** : récupère toutes les annonces via le DAO.
- **AnnonceList.jsp** : tableau avec liens « Modifier » et « Supprimer ».

### Mise à jour
- **AnnonceUpdateServlet** : paramètre `id` dans l’URL (`/AnnonceUpdate?id=123`). `doGet()` affiche le formulaire pré-rempli ; `doPost()` enregistre les modifications.
- **AnnonceUpdate.jsp** : formulaire valorisé avec les données de l’annonce.

### Suppression
- **AnnonceDeleteServlet** : paramètre `id` dans l’URL (`/AnnonceDelete?id=123`), supprime l’annonce puis redirige vers la liste. Confirmation via `confirm()` dans le lien (AnnonceList.jsp).

### Accès
- Depuis la page d’accueil : liens « Liste des annonces » et « Ajouter une annonce ».

---

## Lancer l’application

1. Construire : `./mvnw clean package`
2. Déployer le WAR dans Tomcat (ou utiliser un plugin Maven Tomcat).
3. Accéder à : `http://localhost:8080/tp1_DevAv/` (adapter le port et le contexte si nécessaire).
