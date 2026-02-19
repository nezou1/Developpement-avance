# MasterAnnonce – TP Dev Avancé #3

Backend API REST sécurisé (JAX-RS, JPA/Hibernate), sans Spring. L’application expose une API JSON sous le préfixe `/api`, avec authentification par token et règles métier sur les annonces.

---

## Architecture (TP3)

Architecture en **couches** :

| Couche | Rôle |
|--------|------|
| **API REST (JAX-RS)** | Ressources sous `/api` : `HelloWorldResource`, `ParamsResource`, `AnnonceResource`, `LoginResource`. DTOs en entrée/sortie, pas de logique métier dans les ressources. |
| **Sécurité** | `AuthFilter` (ContainerRequestFilter) : vérification du header `Authorization: Bearer <token>` sur les chemins protégés ; chemins publics : `login`, `helloWorld`, `params`. `TokenStore` en mémoire (token → userId). |
| **Service** | `AnnonceService` : logique métier, transactions, règles (auteur seul peut modifier/supprimer, annonce PUBLISHED non modifiable, archivage obligatoire avant suppression). |
| **Persistence** | Repositories JPA (JPQL), `JpaUtil`, entités `Annonce` (avec `@Version`), `User`, `Category`. |

- **DTOs** : `AnnonceResponseDto`, `AnnonceCreateRequestDto`, `AnnonceUpdateRequestDto`, `PageDto`, `LoginRequestDto` / `LoginResponseDto`, `ErrorResponseDto`. Mapping via `AnnonceMapper`.
- **Erreurs** : gestion centralisée par `ExceptionMapper` → réponses JSON normalisées (`ErrorResponseDto`) et codes HTTP : 400 (validation), 404 (ressource inexistante), 409 (conflit métier), 500 (erreur interne).

---

## Choix de configuration JAX-RS

- **Implémentation** : **Jersey** (GlassFish) 3.1.5, avec `jersey-container-servlet`, `jersey-hk2`, `jersey-media-json-jackson` pour le JSON.
- **Point d’entrée** : classe `JaxRsApplication` avec `@ApplicationPath("api")`, enregistrée dans `web.xml` via la servlet `ServletContainer` et l’init-param `jakarta.ws.rs.Application`. Toutes les ressources sont sous `http://.../tp1_DevAv/api/...`.
- **Enregistrement explicite** : `getClasses()` retourne un `Set` fixe de classes (ressources, filtre, mappers d’exception). Pas de scan de paquet : chargement maîtrisé, pas de dépendances circulaires, déploiement prévisible.

---

## API REST – Endpoints

| Verbe | URI | Description |
|-------|-----|-------------|
| GET | `/api/helloWorld` | Réponse JSON simple (test). |
| GET | `/api/params` | QueryParams : `name`, `age`. |
| GET | `/api/params/{id}` | PathParam `id`. |
| POST | `/api/login` | Corps JSON `{ "username", "password" }` → `{ "token" }`. |
| GET | `/api/annonces` | Liste paginée (query : `page`, `size`, `keyword`, `categoryId`, `status`). **Protégé.** |
| GET | `/api/annonces/{id}` | Détail d’une annonce. **Protégé.** |
| POST | `/api/annonces` | Création (corps JSON ; auteur = utilisateur connecté si token fourni). **Protégé.** |
| PUT | `/api/annonces/{id}` | Mise à jour (seul l’auteur, annonce non PUBLISHED). **Protégé.** |
| PATCH | `/api/annonces/{id}` | **Bonus** – Mise à jour partielle (même règles que PUT). **Protégé.** |
| DELETE | `/api/annonces/{id}` | Suppression (seul l’auteur, annonce doit être ARCHIVED). **Protégé.** |

Endpoints protégés : envoyer le header **`Authorization: Bearer <token>`** (token obtenu via `POST /api/login`).

---

## Authentification

1. **Login** : `POST /api/login` avec `{ "username": "admin", "password": "admin" }` → réponse `{ "token": "..." }`.
2. **Requêtes protégées** : ajouter à chaque requête le header `Authorization: Bearer <token>`.
3. Absence ou token invalide → **401 Unauthorized**.

**Bonus JAAS** : le login et le filtre utilisent JAAS (LoginContext `MasterAnnonceLogin` pour le login, `MasterAnnonceToken` pour chaque requête protégée). Le Subject est reconstruit à chaque requête (UserPrincipal + RolePrincipal). Pour activer JAAS au démarrage de Tomcat, ajouter l’option JVM :  
`-Djava.security.auth.login.config=<chemin_vers>/jaas.conf`  
(le fichier `jaas.conf` est dans `src/main/resources` ; après build, il se trouve dans le WAR sous `WEB-INF/classes/jaas.conf` — vous pouvez le copier à la racine du serveur et pointer vers ce chemin.)

Utilisateurs de test (après exécution de `sql/05_seed_data.sql`) : `admin` / `admin`, `root` / `root`.

---

## Prérequis

- **Java 11+** (ou 17/20), **Maven**, **Tomcat 10+** (Jakarta EE 10), **PostgreSQL**.
- Base `MasterAnnonce` créée ; tables créées/mises à jour par Hibernate (`hibernate.hbm2ddl.auto=update`) ou via les scripts SQL.

---

## Démarrage

1. Créer la base : `psql -U postgres -f sql/01_create_database.sql`
2. Adapter si besoin dans `src/main/resources/META-INF/persistence.xml` : `jdbc.url`, `jdbc.user`, `jdbc.password`.
3. Données de test (optionnel) : exécuter `sql/05_seed_data.sql` (utilisateurs `admin`/`admin`, `root`/`root` et catégories).
4. Build : `./mvnw clean package`
5. Déployer le WAR dans Tomcat (ex. `target/tp1_DevAv.war`).
6. Accès API : `http://localhost:8080/tp1_DevAv/api/...`  
   Exemple : `GET http://localhost:8080/tp1_DevAv/api/helloWorld`

---

## Problèmes rencontrés et solutions

1. **Port 8080 déjà utilisé** : un autre processus (souvent une instance Tomcat) occupe le port. Arrêter ce processus (`kill <PID>`) ou configurer Tomcat sur un autre port (ex. 8081).

2. **Connexion refusée avec root/root** : le seed initial ne créait que l’utilisateur `admin`/`admin`. Un utilisateur `root`/`root` a été ajouté dans `sql/05_seed_data.sql` ; exécuter ce script (ou l’INSERT correspondant) pour pouvoir se connecter en root.

3. **Réponses 401 sur les annonces** : les endpoints `/api/annonces` sont protégés. Il faut d’abord appeler `POST /api/login` pour obtenir un token, puis envoyer `Authorization: Bearer <token>` sur chaque requête vers les annonces.

4. **Erreur 409 « Une annonce publiée ne peut plus être modifiée »** : règle métier (Ex. 7). Seules les annonces en statut DRAFT ou ARCHIVED peuvent être modifiées via PUT.

5. **Erreur 409 « Archivage obligatoire avant suppression »** : la suppression (DELETE) n’est autorisée que pour une annonce déjà ARCHIVED. Il faut d’abord appeler l’action « Archiver » (ou un endpoint dédié si exposé) avant de supprimer.

6. **Exceptions non interceptées** : toute exception non gérée rendrait l’API inutilisable. Un `GenericExceptionMapper` (ExceptionMapper&lt;Throwable&gt;) renvoie systématiquement une réponse 500 avec un JSON normalisé (`ErrorResponseDto`), afin que l’API reste cohérente même en cas d’erreur interne.

---

## Partie IV – Tests & industrialisation

- **Ex. 8 – Tests Repository** : `AnnonceRepositoryIntegrationTest` (H2 in-memory, jeu de données chargé via `TestDataSeeder` avant les scénarios), tests de pagination, recherche par mot-clé, statut, catégorie, `findByAuthor` avec pagination.
- **Ex. 9 – Tests API REST** : tests unitaires (`AnnonceMapperTest`), tests d’intégration REST (`AnnonceApiIntegrationTest` avec Jersey Test / Grizzly) : vérification des codes HTTP (200, 401, 404) et des payloads (helloWorld, params, login, annonces avec/sans token).
- **Ex. 10** :  
  - **Profils Maven** : `./mvnw test -P unit` (exclut les tests d’intégration et repository), `./mvnw test -P integration` (uniquement les tests *Integration* et repository). **Intérêt de les séparer** : les tests unitaires sont rapides et ne dépendent pas de la BDD/réseau ; on les lance souvent en dev. Les tests d’intégration sont plus lents et valident le comportement global ; on les lance avant un commit ou en CI.  
  - **Logging structuré** : SLF4J + Logback (`logback.xml`), format `timestamp=... level=... logger=... msg="..."` pour faciliter l’analyse et l’agrégation des logs.  
  - **Tests de charge simples** : `LoadTest` (100 requêtes GET helloWorld, seuil de temps).  
  - **Documentation API** : `openapi.yaml` (OpenAPI 3.0) à la racine du projet.

## Bonus implémentés

- **PATCH** : `PATCH /api/annonces/{id}` — mise à jour partielle (même sémantique que PUT), corps JSON avec champs optionnels.
- **JAAS** : `jaas.conf` (MasterAnnonceLogin + MasterAnnonceToken), `DbLoginModule`, `TokenLoginModule`, `UserPrincipal`, `RolePrincipal` ; login et filtre reconstruisent l’identité via JAAS.
- **Tests JAAS** : `DbLoginModuleTest`, `TokenLoginModuleTest` (H2 in-memory, config JAAS en test), `LoginJaasIntegrationTest` (flux login → token → Subject). Lancer avec :  
  `./mvnw test -Dtest="*DbLoginModule*,*TokenLoginModule*,*LoginJaas*"`  
  (nécessite une connexion Maven pour les dépendances de test ; H2 est en scope test.)

## Livrables

- Projet Maven complet (JAX-RS Jersey, JPA/Hibernate, Bean Validation, pas de Spring).
- README : architecture, choix JAX-RS, API, bonus, problèmes et solutions.
- Scripts SQL : `sql/01_create_database.sql`, `sql/04_schema_jpa.sql`, `sql/05_seed_data.sql`.
- Tests automatisés : tests Repository (Ex. 8), tests API unitaires et intégration (Ex. 9), tests JAAS (bonus), profils unit/integration (Ex. 10), test de charge (LoadTest).
- Postman : collection à fournir pour tester les endpoints (login puis annonces avec token).

---

## Contexte – TP AIR #1 & #2

L’application conserve l’interface JSP/Servlets (liste, détail, création, modification, login par session) du TP2. Le TP3 ajoute une **API REST** en parallèle sous `/api`, utilisable sans JSP (client JSON uniquement). Modèle et couche service sont partagés ; la sécurité API est stateless (token), celle des JSP reste par session.

### Rappel TP2

- **Web** : Servlets, JSP, filtre d’authentification.
- **Service** : `AnnonceService`, transactions.
- **Persistence** : Repositories JPA (JPQL), `JpaUtil`.
- Connexion possible via l’écran JSP avec `admin`/`admin` (ou `root`/`root` après seed).

### Lancer l’application

1. `./mvnw clean package`
2. Déployer `target/tp1_DevAv.war` dans Tomcat.
3. Accueil JSP : `http://localhost:8080/tp1_DevAv/`
4. API : `http://localhost:8080/tp1_DevAv/api/...` (voir tableau des endpoints ci-dessus).
