# MasterAnnonce – TP Dev Avancé #4 (Spring Boot)

API REST Spring Boot (migration depuis TP3). Sécurité JWT, Spring Data JPA, MapStruct, OpenAPI, Docker, CI.

---

## Architecture (TP4)

| Couche | Rôle |
|--------|------|
| **Controller** | `AnnonceController`, `AuthController`, `MetaController`. DTO uniquement, `@Valid`, codes HTTP. |
| **Service** | `AnnonceService` : logique métier, transactions, conversions via MapStruct. |
| **Repository** | Spring Data JPA : `AnnonceRepository`, `UserRepository`, `CategoryRepository`. Specifications pour recherche multi-critères. |
| **Sécurité** | JWT (signé, userId, rôles, expiration). `JwtFilter`, `SecurityFilterChain` stateless. Rôles : ROLE_USER, ROLE_ADMIN. |
| **Logging** | AOP `@Around` sur les services (durée, exceptions). Correlation ID (MDC). |

- **DTOs** : AnnonceResponseDto, AnnonceCreateRequestDto, AnnonceUpdateRequestDto, PageDto, LoginRequestDto/LoginResponseDto, ErrorResponseDto. Mapping MapStruct (AnnonceMapper, UserMapper, CategoryMapper).
- **Erreurs** : `@RestControllerAdvice` → ErrorResponseDto, 400/401/403/404/409/500.

---

## Démarrage

1. PostgreSQL : créer la base `MasterAnnonce` (ex. `sql/01_create_database.sql`).
2. `./mvnw spring-boot:run` — l'application démarre sur **http://localhost:8080**.
3. Au premier démarrage (base vide), les utilisateurs `admin` / `admin` et `root` / `root` sont créés (mots de passe BCrypt).

---

## API REST

| Verbe | URI | Description |
|-------|-----|-------------|
| POST | `/api/auth/login` | Corps `{ "username", "password" }` → `{ "token" }`. JWT signé, expiration. |
| GET | `/api/annonces` | Liste paginée (q, status, categoryId, authorId, fromDate, toDate, sort, page, size). **Protégé.** |
| GET | `/api/annonces/{id}` | Détail. **Protégé.** |
| POST | `/api/annonces` | Création. **Protégé.** |
| PUT | `/api/annonces/{id}` | Mise à jour complète (seul l'auteur, annonce non PUBLISHED). **Protégé.** |
| PATCH | `/api/annonces/{id}` | Mise à jour partielle (champs null ignorés). **Protégé.** |
| DELETE | `/api/annonces/{id}` | Suppression (seul l'auteur, annonce ARCHIVED). **Protégé.** |
| POST | `/api/annonces/{id}/archive` | Archivage. **Réservé ADMIN.** |
| GET | `/api/meta/annonces` | Champs triables / filtrables (introspection). **Protégé.** |

Endpoints protégés : header **`Authorization: Bearer <token>`**.

---

## Exercices réalisés

- **Ex. 1** : Migration Spring Boot 3.5.5 (pom, application.yml, port 8080).
- **Ex. 2** : Endpoints REST Spring MVC, MapStruct (AnnonceMapper, UserMapper, CategoryMapper), DTOs uniquement. PATCH partiel via `@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)`.
- **Ex. 3** : Spring Data JPA, pagination, Specifications (AnnonceSpecifications), introspection (`/api/meta/annonces`).
- **Ex. 4** : POST `/api/auth/login` → JWT signé (userId, rôles, expiration).
- **Ex. 5** : SecurityFilterChain, JwtFilter, stateless, publics `/api/auth/login`, protégés `/api/**`, ROLE_USER / ROLE_ADMIN.
- **Ex. 6** : Règles métier (auteur, PUBLISHED non modifiable), @PreAuthorize, AOP logging (durée, exceptions), Correlation ID (MDC).
- **Ex. 7** : Tests unitaires service (Mockito) – 9 cas : findById, create, update (auteur, PUBLISHED), delete (auteur, non archivé), archive (ok + notFound).
- **Ex. 8** : Tests d'intégration REST (MockMvc) – login valide/invalide, 401 sans token, 401 token invalide, 403 rôle insuffisant, 404 non trouvé, 201 création.
- **Ex. 9** : Base de test H2 in-memory (profil `test`). Voir justification ci-dessous.
- **Ex. 10** : SpringDoc OpenAPI, `/swagger-ui.html`, exemples.
- **Ex. 11** : Actuator `/actuator/health`, `/actuator/info`, health PostgreSQL.
- **Ex. 12** : Dockerfile multi-stage, docker-compose (app + postgres).
- **Ex. 13** : CI GitHub Actions (`.github/workflows/ci.yml`), checkout, Java 17, cache Maven, `mvn clean verify`, artifact `master-annonce-jar`.

---

## Docker

```bash
docker-compose up --build
```

Lance PostgreSQL et l'application. API : http://localhost:8080.

---

## CI

Fichier : `.github/workflows/ci.yml`.

- Déclenchement : push sur toutes les branches, pull_request vers main/master.
- Étapes : checkout → Java 17 (Temurin) + cache Maven → `mvn -B clean verify` → upload artifact `master-annonce-jar`.
- Les tests utilisent H2 (profil `test`), pas de Docker requis dans la CI.

**Preuve du dernier workflow** : consultez l'onglet **Actions** du dépôt GitHub pour voir le dernier run vert et télécharger l'artifact `master-annonce-jar`.

---

## Collection Postman

Fichier : [`postman/MasterAnnonce.postman_collection.json`](postman/MasterAnnonce.postman_collection.json)

Importer dans Postman. Variables : `baseUrl = http://localhost:8080`, `token` (rempli automatiquement après login).

---

## Choix de la base de données en CI

**Stratégie retenue : H2 in-memory (profil `test`)**

Justification : les tests d'intégration s'exécutent avec un profil Spring Boot dédié (`test`) qui substitue PostgreSQL par une base H2 en mémoire. Ce choix est motivé par :

1. **Simplicité et rapidité** : H2 démarre instantanément, sans agent Docker ni service externe dans le pipeline.
2. **Isolation garantie** : chaque exécution repart d'une base vide (`create-drop`), sans état résiduel entre les tests.
3. **Reproductibilité** : la CI s'exécute sur n'importe quelle machine sans pré-requis d'infrastructure.
4. **Compromis acceptable** : le schéma JPA est identique (Hibernate génère le DDL pour les deux dialectes) et les règles métier ne dépendent pas de fonctionnalités spécifiques à PostgreSQL.

La dépendance Testcontainers est conservée dans le `pom.xml` pour permettre des tests d'intégration "réels" en local (avec Docker) si nécessaire.

---

## Problèmes rencontrés et solutions

### 1. Lazy loading dans les logs AOP
**Problème** : le `LoggingAspect` interceptait les méthodes de service et tentait de sérialiser les objets retournés pour les logger. Les entités JPA avec des relations `FetchType.LAZY` (ex. `author`, `category` sur `Annonce`) déclenchaient un `LazyInitializationException` hors contexte de session Hibernate.

**Solution** : ne jamais logger l'objet retourné directement. L'aspect ne logue que le nom de la méthode, la durée et le type d'exception, sans toucher aux objets métier. Les DTOs (retournés par les services) ne posent pas ce problème puisque le mapping MapStruct s'effectue à l'intérieur de la transaction.

### 2. PATCH vs PUT – mise à jour partielle
**Problème** : MapStruct, par défaut, écrase tous les champs de l'entité cible avec les valeurs du DTO, y compris les `null`. Utiliser la même méthode `updateEntity` pour PUT et PATCH effaçait les champs non envoyés par le client.

**Solution** : ajout d'une méthode `patchEntity` distincte dans `AnnonceMapper`, annotée avec `@BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)`. MapStruct ignore alors les propriétés null du DTO source, permettant une mise à jour vraiment partielle. Le contrôleur PATCH appelle `service.patch()` qui utilise `patchEntity`, tandis que PUT continue d'utiliser `updateEntity`.

### 3. BadCredentialsException retournait HTTP 500
**Problème** : lors d'un login avec un mauvais mot de passe, `AuthenticationManager.authenticate()` lève une `BadCredentialsException`. Le `@RestControllerAdvice` avait un handler `Exception.class` générique qui la capturait et retournait HTTP 500 au lieu de 401.

**Solution** : ajout d'un handler spécifique `@ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})` dans `GlobalExceptionHandler` retournant HTTP 401 avec un message générique "Identifiants invalides" (sans divulguer si c'est le login ou le mot de passe qui est incorrect).

### 4. Gestion des rôles simplifiée
**Problème** : l'entité `User` ne possède pas de champ `roles` en base de données, rendant impossible l'attribution de rôles différents par utilisateur.

**Solution** : pour ce TP, `UserDetailsServiceImpl` attribue systématiquement `ROLE_USER` et `ROLE_ADMIN` à tous les utilisateurs authentifiés. En production, il faudrait ajouter une relation `@ManyToMany` entre `User` et une entité `Role`, ou un champ `@ElementCollection` de rôles.

### 5. Tests d'intégration avec H2 vs PostgreSQL
**Problème** : certaines fonctionnalités JPQL (notamment les jointures fetch dans `findByIdWithAuthorAndCategory`) pouvaient avoir un comportement légèrement différent entre les dialectes H2 et PostgreSQL.

**Solution** : la requête JPQL utilisée (`LEFT JOIN FETCH`) est standard et supportée par les deux dialectes. Les tests ont été vérifiés avec H2 et l'application testée manuellement avec PostgreSQL via Docker Compose.
