# Tickets Manage — API

API REST de gestion de billetterie événementielle : événements, billets, réservations, ventes et utilisateurs.
Construite avec **Spring Boot 4** (Java 21), **Spring Data JPA / Hibernate** et **PostgreSQL**, sécurisée par **JWT**.

Elle alimente deux applications :

| Dépôt | Rôle |
|-------|------|
| [`tickets-manage-api`](https://github.com/Tickets-management/tickets-manage-api) | Cette API |
| [`tickets-management-ui`](https://github.com/Tickets-management/tickets-management-ui) | Site public (Next.js) : catalogue, inscription, réservations |
| [`ticket-manage-dashboard`](https://github.com/Tickets-management/ticket-manage-dashboard) | Tableau de bord d'administration (React Admin) |

> Projet réalisé en 2025, mis à jour en 2026 (Spring Boot 4, sécurité, migrations Flyway, tests).
> L'état d'origine est conservé par le tag [`v1-2025`](https://github.com/Tickets-management/tickets-manage-api/tree/v1-2025).

## Fonctionnalités

- **Catalogue public** : événements paginés, recherche par titre, lieu et date, billets par événement.
- **Comptes** : inscription, connexion par jeton JWT, profil ; mots de passe hachés en BCrypt.
- **Réservations** : contrôle du stock et de la limite de billets par personne, annulation (avec remise en stock)
  tant que l'événement n'a pas eu lieu, historique des événements à venir et passés.
- **Administration** (rôle `ADMIN`) : gestion des événements, billets, ventes, images et utilisateurs, statistiques.
- **Documentation interactive** : spec OpenAPI générée et interface Swagger.

## Stack

Java 21 · Spring Boot 4.1 · Spring Security · JWT (jjwt) · Spring Data JPA / Hibernate 7 · PostgreSQL · Flyway ·
springdoc-openapi · JUnit 5 · Mockito · Lombok · Maven

## Prérequis

- **Java 21**
- **PostgreSQL** (port 5432 par défaut)
- Maven n'est pas nécessaire : le wrapper `./mvnw` est fourni.

## Configuration

L'application lit sa configuration dans des variables d'environnement :

| Variable | Rôle | Exemple / défaut |
|----------|------|------------------|
| `DB_HOST`, `DB_PORT`, `DB_NAME` | Serveur et base PostgreSQL | `localhost`, `5432`, `tickets_manage` |
| `DB_USERNAME`, `DB_PASSWORD` | Identifiants PostgreSQL | `postgres` / *secret* |
| `JWT_SECRET` | Clé de signature des jetons, **32 caractères minimum** (l'API refuse de démarrer sinon) | `openssl rand -base64 48` |
| `JWT_EXPIRATION` | Durée de validité d'un jeton, format ISO-8601 | défaut `PT8H` (8 h) |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Compte administrateur créé au démarrage s'il n'existe pas | `admin@example.com` / *secret* |
| `ADMIN_NAME` | Nom de ce compte | défaut `Administrateur` |
| `CORS_ALLOWED_ORIGINS` | Origines autorisées, séparées par des virgules | défaut `http://localhost:5173,http://localhost:3000` |
| `FLYWAY_LOCATIONS` | Emplacements des migrations ; ajouter `classpath:db/demo` pour les données de démonstration | défaut `classpath:db/migration` |

> Le compte administrateur est créé une seule fois, avec un mot de passe haché. Un compte existant n'est jamais
> modifié : changer `ADMIN_PASSWORD` après coup n'a pas d'effet.

## Lancement

```bash
createdb -U postgres tickets_manage

export DB_HOST=localhost DB_PORT=5432 DB_NAME=tickets_manage
export DB_USERNAME=postgres DB_PASSWORD=postgres
export JWT_SECRET="$(openssl rand -base64 48)"
export ADMIN_EMAIL=admin@example.com ADMIN_PASSWORD='choisir-un-mot-de-passe'
export FLYWAY_LOCATIONS=classpath:db/migration,classpath:db/demo   # optionnel : données de démo

./mvnw spring-boot:run
```

L'API écoute sur **http://localhost:8080**, la documentation sur **http://localhost:8080/swagger-ui.html**.

## Base de données

Le schéma est géré par **Flyway** : au démarrage, les migrations de `src/main/resources/db/migration` qui n'ont pas
encore été appliquées le sont automatiquement. Hibernate se contente de **vérifier** que le schéma correspond aux
entités (`ddl-auto=validate`).

| Migration | Contenu |
|-----------|---------|
| `V1__initial_schema.sql` | Tables `users`, `events`, `tickets`, `reservations`, `ticket_sales`, `event_image` |
| `V2__index_foreign_keys.sql` | Index sur les clés étrangères et la date des événements |
| `V3__events_created_at_with_time_zone.sql` | `events.created_at` avec fuseau horaire |
| `db/demo/R__demo_data.sql` | Données de démonstration : 6 événements et leurs billets (optionnel, rejouable) |

- Une base créée **avant Flyway** est enregistrée à la version 1 sans être modifiée : seules les migrations
  suivantes s'appliquent.
- Pour faire évoluer le schéma, ajouter un fichier `V4__description.sql` ; ne jamais modifier une migration déjà appliquée.

## Utilisation

### Authentification

```bash
TOKEN=$(curl -s -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"choisir-un-mot-de-passe"}' \
  http://localhost:8080/users/login | python3 -c "import json,sys; print(json.load(sys.stdin)['token'])")

curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/users/admin/paginate
```

`POST /users/login` renvoie `{"token", "tokenType", "expiresIn", "role"}` (le champ `username` est accepté à la place
d'`email`). Le jeton s'envoie ensuite dans l'en-tête `Authorization: Bearer <jeton>`.

### Droits d'accès

| Accès | Routes |
|-------|--------|
| **Public** | `POST /users/login`, `POST /users/signup`, consultation (`GET`) des événements, billets et images, documentation |
| **Utilisateur connecté** | Réservations et profil — uniquement pour son propre compte |
| **ADMIN** | Routes `*/admin/**`, création / modification / suppression des événements et billets, gestion des utilisateurs, listes de toutes les réservations |

### Codes de réponse

| Code | Signification |
|------|---------------|
| `401` | Jeton absent, invalide ou expiré ; identifiants de connexion incorrects |
| `403` | Rôle insuffisant, ou action sur le compte / la réservation de quelqu'un d'autre |
| `404` | Ressource introuvable |
| `400` | Requête invalide (quantité ≤ 0, limite par personne dépassée, champ manquant) |
| `409` | Conflit : email déjà utilisé, stock insuffisant, réservation déjà annulée ou événement passé |

Les erreurs sont renvoyées au format `{"error": "message"}`.

La liste complète des routes, avec leurs paramètres, est disponible dans **Swagger UI** (`/swagger-ui.html`) et
au format OpenAPI 3.1 sur `/v3/api-docs`.

## Tests

```bash
# Tests unitaires et web (sans base de données)
./mvnw test -Dtest='!TicketsManageApiApplicationTests'

# Tous les tests, y compris le démarrage complet (nécessite PostgreSQL et les variables ci-dessus)
./mvnw test
```

Ils couvrent les jetons JWT, le hachage et la migration des mots de passe, les règles d'accès route par route,
la propriété des réservations, la logique de stock et d'annulation, et le contrôleur des événements.

## Structure

```
src/main/java/hei/school/ticketsmanageapi/
├── config/       # Sécurité (Spring Security, filtre JWT, CORS), OpenAPI, compte admin initial
├── controller/   # Contrôleurs REST et gestion centralisée des erreurs
├── dto/          # Objets de réponse (connexion, erreurs, événements)
├── exception/    # Exceptions métier (404, 409...)
├── model/        # Entités JPA et énumérations
├── repository/   # Accès aux données (Spring Data JPA)
└── service/      # Logique métier, jetons JWT
src/main/resources/
└── db/
    ├── migration/  # Migrations Flyway versionnées (schéma)
    └── demo/       # Données de démonstration optionnelles
```
