# Missionary Runway Backend

A Spring Boot REST API for the **Missionary Runway Manager**, a tool for tracking how long a missionary's funding will last. A missionary's *runway* is the number of months their current balance (held in US dollars) covers at their monthly cost (in their local currency), after adjusting for currency exchange and a safety buffer.

The companion front end is [missionary-runway-frontend](https://github.com/TI-Explorer/missionary-runway-frontend).

## Features

- **REST API** for listing and saving missionaries, listing regions, and getting a missionary's runway
- **Relational data model** covering missionaries, regions, donors, donations, currencies, and users
- **Runway calculation** in a dedicated service layer: `months = (USD balance x exchange rate x safety buffer) / monthly cost in local currency`, rounded down
- **Inflation projection** that compounds a starting amount at 3% a year, applied monthly, over five years
- **Automatic schema creation**: Hibernate builds the PostgreSQL tables on startup

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0.0 (Spring Web MVC) |
| Persistence | Spring Data JPA / Hibernate |
| Database | PostgreSQL |

## Architecture

All classes live in the `com.missonary.runway_backend` package under `src/main/java`:

```
src/main/
├── java/com/missonary/runway_backend/
│   ├── RunwayBackendApplication.java   Spring Boot entry point
│   ├── MissionaryController.java       REST endpoints (/missionaries)
│   ├── RegionController.java           REST endpoint (/regions)
│   ├── RunwayService.java              Runway, inflation, and balance logic
│   ├── Missionary.java                 Entities (JPA)
│   ├── Region.java
│   ├── Donor.java
│   ├── Donation.java
│   ├── Currency.java
│   ├── User.java
│   └── *Repository.java                One Spring Data repository per entity
└── resources/
    └── application.properties          Database and Hibernate configuration
```

**Layers:** controller (HTTP) -> repository (database), with a service class holding the calculation logic.

### Data model

| Entity | Relationships |
|---|---|
| `Missionary` | Belongs to one `Region` |
| `Region` | Has many missionaries |
| `Donor` | Has many donations |
| `Donation` | Belongs to one `Donor` and one required `Missionary` |
| `Currency` | Standalone (code, name, current rate) |
| `User` | Optionally linked to one `Missionary` (stored in the `app_user` table) |

The reverse sides of the `Region` and `Donor` relationships are excluded from JSON output to prevent infinite serialization loops.

### Engineering details worth noting

- **Spring Data repositories** provide CRUD with no hand-written SQL, plus derived queries such as `DonationRepository.findByMissionaryId` and `UserRepository.findByUsername`.
- **Constructor injection** is used for the controllers' dependencies (the repositories and `RunwayService`).
- **Service layer** keeps the financial calculations separate from the HTTP layer.
- **Overloaded methods** in `RunwayService.adjustBalance` handle both additions and deductions.
- **CORS** is configured on both controllers for the front end's origin.

## API

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/missionaries` | Returns all missionaries as JSON |
| POST | `/missionaries` | Saves a missionary and returns the saved record. If the body includes an existing `id`, that record is updated instead (the front end's Add Donation screen relies on this). |
| GET | `/missionaries/{id}/runway` | Returns the runway in whole months as a number |
| GET | `/regions` | Returns all regions as JSON |

**Missionary fields**

| Field | Description |
|---|---|
| `firstName`, `lastName` | The missionary's name |
| `currencyIndex` | Position (0 to 3) in the service's built-in exchange rate table (see below). Needed for the runway calculation. |
| `monthlyCostIndex` | Monthly cost in the missionary's **local currency**; the divisor in the runway calculation |
| `currentBalance` | Funds currently available, in **US dollars** |
| `region` | Optional; the `id` of an existing region, e.g. `{"id": 1}` |

**Example**

```bash
curl -X POST http://localhost:8080/missionaries \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jane","lastName":"Doe","currencyIndex":0,"monthlyCostIndex":2500.0,"currentBalance":15000.0}'

curl http://localhost:8080/missionaries
```

### Runway

`GET /missionaries/{id}/runway` returns a single whole number: the months of funding left.

```bash
curl http://localhost:8080/missionaries/1/runway
```

The balance is stored in US dollars, so it is converted into the missionary's local currency before being compared with their monthly cost:

```
months = floor( currentBalance x exchange rate x safety buffer / monthlyCostIndex )
```

| `currencyIndex` | Currency | Exchange rate (per 1 USD) | Safety buffer |
|---|---|---|---|
| 0 | USD | 1.00 | 1.00 |
| 1 | KES (Kenyan shilling) | 129.50 | 0.95 |
| 2 | EUR | 0.92 | 0.99 |
| 3 | THB (Thai baht) | 34.50 | 0.97 |

The safety buffer is the share of the money expected to survive fees and transfers. The rates are fixed values in `RunwayService`, not live rates.

*Example:* a missionary in Kenya (`currencyIndex` 1) with $15,000 and a monthly cost of 200,000 KES: 15,000 x 129.50 x 0.95 = 1,845,375 KES, divided by 200,000 = 9.2, so the runway is **9** months.

Special results:

| Result | Meaning |
|---|---|
| `-1` | The missionary id does not exist, or `currencyIndex` is outside 0 to 3 |
| `999` | The monthly cost is zero or negative (effectively no limit) |

## Getting Started

### Prerequisites

- Java 21
- PostgreSQL, installed and running locally

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/TI-Explorer/missionary-runway-backend.git
   cd missionary-runway-backend
   ```
2. **Create the database.** The app expects a database named `missionary_db` on `localhost:5432`:
   ```sql
   CREATE DATABASE missionary_db;
   ```
3. **Create a `.env` file** in the project root, next to `pom.xml`, with your local database settings. This file is git-ignored, so it stays on your machine:
   ```
   DB_PASSWORD=your-postgres-password
   DB_USERNAME=postgres
   DB_URL=jdbc:postgresql://localhost:5432/missionary_db
   ```

   | Variable | Required | Default |
   |---|---|---|
   | `DB_PASSWORD` | Yes | none (the app will not start without it) |
   | `DB_USERNAME` | Yes | none |
   | `DB_URL` | Yes | none |

   Write the values without quotes. The app loads this file automatically (see `spring.config.import` in `application.properties`), so there is nothing else to configure. You can also set the same names as regular environment variables instead of using a file.
4. **Run the app** from the project root, so the `.env` file is found
   ```bash
   ./mvnw spring-boot:run        # Mac/Linux
   mvnw.cmd spring-boot:run      # Windows
   ```
   Hibernate creates the tables on first start (`spring.jpa.hibernate.ddl-auto=update`), and SQL statements are logged to the console.
5. **Add at least one region.** There is no endpoint for creating regions yet, so insert one with SQL after the first start (the tables don't exist until then). The front end's Add Missionary form needs a region to choose from:
   ```sql
   INSERT INTO region (region_name, director_name) VALUES ('East Africa', 'Example Director');
   ```

### Running the tests

```bash
./mvnw test
```

The only test is a Spring context-load smoke test. It starts the whole app, so PostgreSQL must be reachable and the same `.env` file (or environment variables) must be in place, or it will fail.

### Using it with the front end

The API accepts cross-origin requests only from `http://localhost:5173`, so run the front end on that port (see the front end's README).

## Known Limitations and Roadmap

- **No authentication yet.** The `User` entity has a plain `password` field and no security layer is configured; passwords must be hashed (for example with BCrypt) before this is used for real logins.
- **Limited endpoints.** Missionaries can be listed, saved, and have their runway calculated, and regions can be listed. Delete, plus endpoints for creating regions and for donations, donors, and currencies, are still to come.
- **Currency rates are hardcoded** in `RunwayService` rather than read from the `Currency` entity, so rates can't be updated without a code change.
- **Input handling.** There is no request validation. The runway calculation returns `-1` for a `currencyIndex` outside 0 to 3 and `999` for a zero monthly cost, but a missionary saved without a `currencyIndex`, `currentBalance`, or `monthlyCostIndex` will cause an error (HTTP 500) when its runway is requested.
- **Money uses `Double`.** `BigDecimal` is the safer choice for currency.
- **Test coverage is minimal.** The runway and inflation math are good candidates for unit tests.
