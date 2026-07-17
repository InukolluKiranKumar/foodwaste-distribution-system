# Food Waste Distribution System

**Live API:** https://foodwaste-distribution-system-by-inukollu-kirankumar.up.railway.app 
| **GitHub:** https://github.com/InukolluKiranKumar/foodwaste-distribution-system

A REST API that connects food donors (restaurants, households, caterers, grocery stores) with NGOs/shelters
to redistribute surplus food before it goes to waste. Built with Java, Spring Boot, Spring Data JPA, and MySQL.

## Problem it solves

Restaurants and households often have surplus edible food with nowhere to go before it spoils, while NGOs
need a reliable way to discover what's available nearby and claim it before it expires. This system models
that workflow end-to-end: a donor lists food, it becomes visible to NGOs, an NGO claims it, and the claim is
tracked through to completed pickup.

## Tech Stack

- Java 17
- Spring Boot 3.3 (Web, Data JPA, Validation)
- MySQL 8
- Maven
- JUnit 5 + Mockito (unit tests)

## Architecture

```
Controller -> Service -> Repository -> Database
```

- **Entities**: `Donor`, `Recipient`, `FoodDonation`, `Distribution`
- **DTOs** separate the public API contract from persistence models
- **GlobalExceptionHandler** (`@RestControllerAdvice`) returns consistent JSON error bodies for
  validation failures, missing resources (404), and invalid state transitions (409)
- **Service layer** owns all business rules (e.g. a donation can only be claimed once, expired
  donations can't be claimed, only `AVAILABLE` donations can be edited)

## Core Workflow

1. A **Donor** registers and creates a **FoodDonation** listing (food type, quantity, pickup location, expiry time).
2. The listing appears in `GET /api/donations/available` for NGOs to browse.
3. A **Recipient** (NGO) claims it via `POST /api/donations/{id}/claim` — this creates a **Distribution**
   record and moves the donation to `CLAIMED`.
4. Once the NGO physically picks up the food, `PUT /api/distributions/{id}/complete` marks it `DISTRIBUTED`.
5. A background-style sweep (`expireOverdueDonations`, triggered on each read of the available list) flips
   any donation past its expiry time to `EXPIRED` so stale listings never show as claimable.

## Setup

1. Create a MySQL database (or let the app create it — see `application.properties`, which uses
   `createDatabaseIfNotExist=true`).
2. Update `src/main/resources/application.properties` with your MySQL username/password.
3. Run:
   ```
   mvn spring-boot:run
   ```
4. The API is available at `http://localhost:8080`.

## API Endpoints

### Donors
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/donors` | Register a donor |
| GET | `/api/donors` | List all donors |
| GET | `/api/donors/{id}` | Get a donor |
| PUT | `/api/donors/{id}` | Update a donor |
| DELETE | `/api/donors/{id}` | Delete a donor |

### Recipients (NGOs)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/recipients` | Register a recipient |
| GET | `/api/recipients` | List all recipients |
| GET | `/api/recipients/{id}` | Get a recipient |
| PUT | `/api/recipients/{id}` | Update a recipient |
| DELETE | `/api/recipients/{id}` | Delete a recipient |

### Food Donations
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/donations` | Create a donation listing |
| GET | `/api/donations` | List all donations |
| GET | `/api/donations/available` | List currently claimable donations |
| GET | `/api/donations/{id}` | Get a donation |
| GET | `/api/donations/donor/{donorId}` | List a donor's donations |
| PUT | `/api/donations/{id}` | Update a donation (only if `AVAILABLE`) |
| DELETE | `/api/donations/{id}` | Cancel a donation (only if `AVAILABLE`) |

### Claims / Distributions
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/donations/{donationId}/claim` | NGO claims a donation |
| PUT | `/api/distributions/{id}/complete` | Mark pickup as completed |
| PUT | `/api/distributions/{id}/cancel` | Cancel a pending claim (releases donation) |
| GET | `/api/distributions` | List all distributions |
| GET | `/api/distributions/{id}` | Get a distribution |
| GET | `/api/recipients/{recipientId}/distributions` | List an NGO's claims |

## Example Request

```bash
curl -X POST http://localhost:8080/api/donations \
  -H "Content-Type: application/json" \
  -d '{
    "donorId": 1,
    "foodType": "Cooked Rice & Curry",
    "description": "Prepared for an event, unused, still hot",
    "quantity": 15,
    "unit": "kg",
    "pickupLocation": "MG Road, Vijayawada",
    "expiryTime": "2026-07-18T20:00:00"
  }'
```

## Deployment

The app reads its DB config from environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `PORT`),
with local defaults baked in — so the same jar/image runs unmodified locally and in the cloud.

### Option A: Railway (simplest — one platform for app + MySQL)

1. Push this repo to GitHub.
2. On [railway.app](https://railway.app), create a new project → **Deploy from GitHub repo**.
3. Add a **MySQL** plugin from Railway's service catalog — it provisions a database and exposes
   connection variables automatically.
4. In your app service's **Variables** tab, set:
   - `DB_URL` → `jdbc:mysql://${{MySQL.MYSQL_HOST}}:${{MySQL.MYSQL_PORT}}/${{MySQL.MYSQL_DATABASE}}?useSSL=false&serverTimezone=UTC`
   - `DB_USERNAME` → `${{MySQL.MYSQL_USER}}`
   - `DB_PASSWORD` → `${{MySQL.MYSQL_PASSWORD}}`
5. Railway detects the `Dockerfile` automatically and builds/deploys on every push.

### Option B: Render (backend) + Aiven or Clever Cloud (free MySQL)

Render's free managed database is Postgres-only, so for MySQL specifically:
1. Create a free MySQL instance on [Aiven](https://aiven.io) or [Clever Cloud](https://clever-cloud.com).
2. On [render.com](https://render.com), create a **Web Service** from your GitHub repo — Render detects
   the `Dockerfile` automatically.
3. In Render's **Environment** tab, set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` from the credentials
   Aiven/Clever Cloud gives you.
4. Deploy — Render rebuilds automatically on every push to your main branch.

### Local Docker run (test before deploying)

```bash
docker build -t foodwaste-api .
docker run -p 8080:8080 \
  -e DB_URL="jdbc:mysql://host.docker.internal:3306/foodwaste_db?useSSL=false&serverTimezone=UTC" \
  -e DB_USERNAME=root \
  -e DB_PASSWORD=your_mysql_password \
  foodwaste-api
```

## Repository Structure

```
foodwaste-distribution-system/
├── src/main/java/com/kiran/foodwaste/
│   ├── controller/     REST endpoints
│   ├── service/        Business logic
│   ├── repository/     Spring Data JPA interfaces
│   ├── entity/          JPA-mapped tables
│   ├── dto/              Request/response contracts
│   ├── enums/           Status enums
│   └── exception/       Custom exceptions + global handler
├── src/test/java/…       Unit tests
├── src/main/resources/
│   └── application.properties
├── Dockerfile
├── pom.xml
└── README.md
```

## Possible Next Steps

- Add Spring Security with role-based auth (DONOR / NGO / ADMIN)
- Add pagination to list endpoints
- Add a scheduled job (`@Scheduled`) to run the expiry sweep automatically instead of on-read
- Add geolocation-based matching (nearest NGO to a donation)
