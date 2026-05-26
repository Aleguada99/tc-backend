# 🎾 Tennis Connect — Backend

> Spring Boot 3 + PostgreSQL + JWT  
> Backend Programming — Final Project

---

## 📋 Table of Contents

- [Project Overview](#project-overview)
- [Technologies Used](#technologies-used)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Environment Variables](#environment-variables)
- [Running the Application](#running-the-application)
- [Demo Credentials](#demo-credentials)
- [Domain Model (8 Tables)](#domain-model)
- [User Roles](#user-roles)
- [REST API Endpoints](#rest-api-endpoints)
- [Custom Queries](#custom-queries)
- [Third-Party APIs](#third-party-apis)
- [Error Handling](#error-handling)
- [Postman Collection](#postman-collection)
- [General Requirements Coverage](#general-requirements-coverage)

---

## Project Overview

**Tennis Connect Backend** è un'API REST completa per la piattaforma Tennis Connect ATP.

Il sistema espone endpoint per gestire giocatori, tornei, match, articoli, video e commenti, con autenticazione JWT e 3 ruoli distinti (USER, EDITOR, ADMIN). Si integra con **Cloudinary** per le immagini e **Mailgun** per le email di benvenuto.

---

## Technologies Used

| Category | Technology | Version |
|---|---|---|
| Framework | Spring Boot | 3.3.4 |
| Language | Java | 17 |
| Database | PostgreSQL | 15+ |
| ORM | Spring Data JPA / Hibernate | — |
| Security | Spring Security + JWT | — |
| JWT Library | jjwt | 0.12.6 |
| Image Upload | Cloudinary SDK | 1.38.0 |
| Email | Mailgun REST API | — |
| Build | Maven | 3.9+ |
| Utilities | Lombok | — |

---

## Project Structure

```
src/main/java/it/tennisconnect/backend/
├── TennisConnectApplication.java
├── config/
│   ├── BeansConfig.java          # PasswordEncoder, AuthenticationManager
│   └── SecurityConfig.java      # JWT filter chain, CORS, @PreAuthorize
├── controllers/
│   ├── AuthController.java       # /api/auth/*
│   ├── UserController.java       # /api/users/*
│   ├── ArticleController.java    # /api/articles/*
│   ├── VideoController.java      # /api/videos/*
│   ├── CommentController.java    # /api/comments/*
│   ├── PlayerController.java     # /api/players/*
│   ├── TournamentController.java # /api/tournaments/*
│   └── MatchController.java      # /api/matches/*
├── dto/                          # Records con @Valid annotations
├── entities/
│   ├── User.java                 # Table 1
│   ├── Comment.java              # Table 5
│   ├── Player.java               # Table 6
│   ├── Tournament.java           # Table 7
│   ├── Match.java                # Table 8
│   ├── enums/
│   │   ├── Role.java             # USER, EDITOR, ADMIN
│   │   └── Surface.java          # CLAY, GRASS, HARD
│   └── publication/
│       ├── Publication.java      # Table 2 — base JOINED
│       ├── Article.java          # Table 3 — figlia
│       └── Video.java            # Table 4 — figlia
├── exceptions/
│   ├── ApiExceptions.java        # Gerarchia eccezioni business
│   └── GlobalExceptionHandler.java # @RestControllerAdvice
├── external/
│   ├── cloudinary/               # CloudinaryConfig + CloudinaryService
│   └── mailgun/                  # MailgunProperties + Client + Service
├── mappers/
│   └── MapperUtils.java          # Entity → DTO
├── repositories/                 # JPA Repositories con custom queries
├── security/
│   ├── JwtService.java           # Generazione e validazione token
│   ├── JwtAuthFilter.java        # Filtro Bearer token
│   ├── SecurityUtils.java        # currentUser(), currentUserId()
│   └── UserDetailsServiceImpl.java
├── seed/
│   └── DataSeeder.java           # Popola DB all'avvio (idempotente)
└── services/                     # Business logic
```

---

## Getting Started

### Prerequisiti

- Java 17+
- Maven 3.9+
- PostgreSQL 15+

### Installazione

```bash
# 1. Clona o estrai il progetto
cd tc-backend

# 2. Crea il database PostgreSQL
psql -U postgres -c "CREATE DATABASE tennisconnect_db;"

# 3. Configura le variabili d'ambiente (vedi sezione sotto)

# 4. Avvia l'applicazione
~/maven-mvnd/bin/mvnd spring-boot:run
```

---

## Environment Variables

Configura queste variabili d'ambiente (o modificale in `application.properties`):

| Variabile | Descrizione | Default |
|---|---|---|
| `DB_URL` | JDBC URL PostgreSQL | `jdbc:postgresql://localhost:5432/tennisconnect_db` |
| `DB_USER` | Username database | `postgres` |
| `DB_PASSWORD` | Password database | `postgres` |
| `TC_JWT_SECRET` | Chiave segreta JWT (min 32 chars) | valore di sviluppo |
| `TC_CORS_ORIGINS` | Origini CORS consentite | `http://localhost:5173` |
| `CLOUDINARY_CLOUD_NAME` | Cloudinary cloud name | — |
| `CLOUDINARY_API_KEY` | Cloudinary API key | — |
| `CLOUDINARY_API_SECRET` | Cloudinary API secret | — |
| `MAILGUN_ENABLED` | Abilita invio email | `false` |
| `MAILGUN_API_KEY` | Mailgun API key | — |
| `MAILGUN_DOMAIN` | Mailgun domain | — |
| `MAILGUN_FROM` | Mittente email | `noreply@tennisconnect.it` |

> Cloudinary e Mailgun sono opzionali. Il server parte anche senza di loro.

---

## Running the Application

```bash
# Build e avvio
~/maven-mvnd/bin/mvnd spring-boot:run

L'API sarà disponibile su **http://localhost:8080**

Al primo avvio, il `DataSeeder` crea automaticamente utenti, giocatori e tornei di esempio.

---

## Demo Credentials

| Ruolo | Email | Password |
|---|---|---|
| ADMIN | admin@tennisconnect.it | Admin123! |
| EDITOR | editor@tennisconnect.it | Editor123! |
| USER | user@tennisconnect.it | User123! |

---

## Domain Model

### 8 Tabelle + Ereditarietà JOINED

| # | Tabella | Descrizione |
|---|---|---|
| 1 | `users` | Utenti con email, password (BCrypt), ruolo, avatar |
| 2 | `publications` | **Base** della gerarchia JOINED — titolo, data, autore |
| 3 | `articles` | **Figlia** di publications — content, readTime, category |
| 4 | `videos` | **Figlia** di publications — videoUrl, durationSeconds |
| 5 | `comments` | Commenti su pubblicazioni — ManyToOne User + Publication |
| 6 | `players` | Tennisti ATP — ranking, paese, statistiche |
| 7 | `tournaments` | Tornei — nome, location, Surface enum |
| 8 | `matches` | Partite — ManyToOne Tournament + Player1 + Player2 |

**Ereditarietà:** `Publication` usa `@Inheritance(strategy = InheritanceType.JOINED)`. La tabella `publications` contiene i campi comuni; `articles` e `videos` hanno tabelle figlie collegate da FK.

---

## User Roles

| Operazione | USER | EDITOR | ADMIN |
|---|---|---|---|
| Lettura articoli, video, giocatori, tornei | ✅ | ✅ | ✅ |
| Creare/modificare/eliminare commenti | ✅ | ✅ | ✅ |
| Aggiornare proprio profilo e avatar | ✅ | ✅ | ✅ |
| Creare/modificare/eliminare Article | ❌ | ✅ | ✅ |
| Creare/modificare/eliminare Video | ❌ | ✅ | ✅ |
| Creare/modificare/eliminare Player | ❌ | ❌ | ✅ |
| Creare/modificare/eliminare Tournament | ❌ | ❌ | ✅ |
| Creare/eliminare Match | ❌ | ❌ | ✅ |
| GET /users/recent (query nativa) | ❌ | ❌ | ✅ |

---

## REST API Endpoints

### Auth
| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | — | Registrazione + email di benvenuto |
| POST | `/api/auth/login` | — | Login → JWT |
| GET | `/api/auth/me` | JWT | Profilo utente corrente |

### Users
| Method | Path | Auth | Description |
|---|---|---|---|
| GET | `/api/users/me` | JWT | Profilo personale |
| PATCH | `/api/users/me` | JWT | Aggiorna nome/cognome |
| PATCH | `/api/users/me/avatar` | JWT | Upload avatar su Cloudinary |
| GET | `/api/users/recent` | ADMIN | Utenti ultimi 30 giorni (native query) |

### Articles
| Method | Path | Auth | Description |
|---|---|---|---|
| GET | `/api/articles` | — | Lista (filter: `?q=`, `?category=`) |
| GET | `/api/articles/{id}` | — | Dettaglio |
| POST | `/api/articles` | EDITOR/ADMIN | Crea |
| PUT | `/api/articles/{id}` | EDITOR/ADMIN | Aggiorna |
| DELETE | `/api/articles/{id}` | EDITOR/ADMIN | Elimina |

### Players
| Method | Path | Auth | Description |
|---|---|---|---|
| GET | `/api/players` | — | Lista ordinata per ranking (`?q=`, `?country=`) |
| GET | `/api/players/{id}` | — | Dettaglio |
| POST | `/api/players` | ADMIN | Crea |
| PUT | `/api/players/{id}` | ADMIN | Aggiorna |
| POST | `/api/players/{id}/image` | ADMIN | Upload immagine su Cloudinary |
| DELETE | `/api/players/{id}` | ADMIN | Elimina |

### Tournaments
| Method | Path | Auth | Description |
|---|---|---|---|
| GET | `/api/tournaments` | — | Lista (`?surface=CLAY\|GRASS\|HARD`) |
| GET | `/api/tournaments/{id}` | — | Dettaglio |
| POST | `/api/tournaments` | ADMIN | Crea |
| PUT | `/api/tournaments/{id}` | ADMIN | Aggiorna |
| DELETE | `/api/tournaments/{id}` | ADMIN | Elimina |

### Matches
| Method | Path | Auth | Description |
|---|---|---|---|
| GET | `/api/matches` | — | Lista (`?tournamentId=`, `?playerId=`) |
| GET | `/api/matches/{id}` | — | Dettaglio |
| POST | `/api/matches` | ADMIN | Crea |
| DELETE | `/api/matches/{id}` | ADMIN | Elimina |

### Comments
| Method | Path | Auth | Description |
|---|---|---|---|
| GET | `/api/comments?publicationId=` | — | Lista commenti |
| GET | `/api/comments/count?publicationId=` | — | Count JPQL |
| POST | `/api/comments` | JWT | Crea commento |
| DELETE | `/api/comments/{id}` | JWT | Elimina (autore o admin) |

### Videos
| Method | Path | Auth | Description |
|---|---|---|---|
| GET | `/api/videos` | — | Lista |
| GET | `/api/videos/{id}` | — | Dettaglio |
| POST | `/api/videos` | EDITOR/ADMIN | Crea |
| DELETE | `/api/videos/{id}` | EDITOR/ADMIN | Elimina |

---

## Custom Queries

| # | Repository | Metodo | Tipo |
|---|---|---|---|
| 1 | `ArticleRepository` | `findByTitleContainingIgnoreCaseOrderByCreatedAtDesc` | JPA Naming — Filter + Sort |
| 2 | `PlayerRepository` | `findAllByOrderByRankingAsc` | JPA Naming — Sort |
| 3 | `CommentRepository` | `countByPublicationId` (`@Query JPQL`) | JPQL Aggregation |
| 4 | `UserRepository` | `findRecentlyRegistered` (`nativeQuery = true`) | Native SQL |

---

## Third-Party APIs

### 1. Cloudinary (Image Upload)
- **Endpoint:** `PATCH /api/users/me/avatar` e `POST /api/players/{id}/image`
- **Flusso:** il client invia `multipart/form-data`, il server carica su Cloudinary e salva la `secure_url` nel DB
- **Configurazione:** variabili `CLOUDINARY_*`

### 2. Mailgun (Email)
- **Trigger:** `POST /api/auth/register`
- **Flusso:** dopo la registrazione, viene inviata automaticamente un'email HTML di benvenuto
- **Configurazione:** variabili `MAILGUN_*` + `tc.mailgun.enabled=true`
- **Graceful degradation:** se non configurato, logga e continua senza crash

---

## Error Handling

Tutti gli errori restituiscono un JSON strutturato:

```json
{
  "timestamp": "2026-05-15T12:00:00Z",
  "status": 400,
  "error": "Validation failed",
  "message": "Dati non validi",
  "path": "/api/auth/register",
  "fieldErrors": [
    { "field": "email", "message": "Email non valida" },
    { "field": "password", "message": "Password: minimo 6 caratteri" }
  ]
}
```

| Scenario | Status |
|---|---|
| Validazione @Valid fallita | 400 |
| JSON malformato | 400 |
| Credenziali errate | 401 |
| Accesso negato (@PreAuthorize) | 403 |
| Risorsa non trovata | 404 |
| Email già registrata | 409 |
| Cloudinary non raggiungibile | 502 |

---

## Postman Collection

Il file `postman/TennisConnect.postman_collection.json` contiene **tutte le richieste** organizzate in cartelle.

### Come importare

1. Apri Postman → **Import**
2. Seleziona `postman/TennisConnect.postman_collection.json`
3. Esegui prima **Login ADMIN**, **Login EDITOR**, **Login USER** — i token vengono salvati automaticamente nelle variabili
4. Procedi con gli altri test in ordine

---

## General Requirements Coverage

| Requisito | Implementazione |
|---|---|
| ✅ 8+ tabelle con relazioni | User, Publication(JOINED), Article, Video, Comment, Player, Tournament, Match |
| ✅ Ereditarietà JPA | `InheritanceType.JOINED` su Publication → Article + Video |
| ✅ User con email, password, profileImage | Entità User con tutti i campi + Cloudinary |
| ✅ REST APIs | 8 controller, ~30 endpoint |
| ✅ JWT Authentication | JwtService + JwtAuthFilter + SecurityConfig |
| ✅ 3 ruoli distinti | ROLE_USER, ROLE_EDITOR, ROLE_ADMIN con permessi diversi |
| ✅ JPA Naming queries | findByTitle...OrderBy..., findAllByOrderByRanking... |
| ✅ JPQL query | countByPublicationId, findAllByPlayerId |
| ✅ Native SQL query | findRecentlyRegistered (ultimi 30 giorni) |
| ✅ Filtri e ordinamento | ?q=, ?category=, ?surface=, ?country= |
| ✅ Aggregazione | COUNT commenti per pubblicazione |
| ✅ @Valid + error handling | GlobalExceptionHandler con ApiError strutturato |
| ✅ 2 API esterne | Cloudinary (immagini) + Mailgun (email) |
| ✅ README | Questo file |
| ✅ Postman collection | `postman/TennisConnect.postman_collection.json` |
