# Missionary Runway Backend

A Spring Boot REST API for the **Missionary Runway Manager**, a tool for tracking how long a missionary's funding will last. A missionary's *runway* is the number of months their current balance covers at their monthly cost, after adjusting for currency exchange and a safety buffer.

The companion front end is [missionary-runway-frontend](https://github.com/TI-Explorer/missionary-runway-frontend).

## Features

- **REST API** for listing and adding missionaries
- **Relational data model** covering missionaries, regions, donors, donations, currencies, and users
- **Runway calculation** in a dedicated service layer: `months = (balance x exchange rate x safety buffer) / monthly cost`, rounded down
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
- **Constructor injection** is used for the controller's repository dependency.
- **Service layer** keeps the financial calculations separate from the HTTP layer.
- **Overloaded methods** in `RunwayService.adjustBalance` handle both additions and deductions.
- **CORS** is configured on the controller for the front end's origin.

## API

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/missionaries` | Returns all missionaries as JSON |
| POST | `/missionaries` | Creates a missionary and returns the saved record |

**Missionary fields**

| Field | Description |
|---|---|
| `firstName`, `lastName` | The missionary's name |
| `currencyIndex` | Position (0 to 3) in the service's built-in exchange rate table; defaults to 0 if omitted |
| `monthlyCostIndex` | Monthly cost used as the divisor in the runway calculation |
| `currentBalance` | Funds currently available |
| `region` | Optional; the `id` of an existing region, e.g. `{"id": 1}` |

**Example**

```bash
curl -X POST http://localhost:8080/missionaries \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jane","lastName":"Doe","currencyIndex":0,"monthlyCostIndex":2500.0,"currentBalance":15000.0}'

curl http://localhost:8080/missionaries
```

The runway calculation is implemented in `RunwayService` but is not exposed through an endpoint yet.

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
3. **Set your credentials** in `src/main/resources/application.properties` (`spring.datasource.username` and `spring.datasource.password`) to match your local PostgreSQL install.
4. **Run the app**
   ```bash
   ./mvnw spring-boot:run        # Mac/Linux
   mvnw.cmd spring-boot:run      # Windows
   ```
   Hibernate creates the tables on first start (`spring.jpa.hibernate.ddl-auto=update`), and SQL statements are logged to the console.

### Running the tests

```bash
./mvnw test
```

The only test is a Spring context-load smoke test, so PostgreSQL must be reachable when it runs.

### Using it with the front end

The API accepts cross-origin requests only from `http://localhost:5173`, so run the front end on that port (see the front end's README).

## Known Limitations and Roadmap

- **Database password is committed** in `application.properties`. It should come from an environment variable instead, for example `spring.datasource.password=${DB_PASSWORD}`.
- **No authentication yet.** The `User` entity has a plain `password` field and no security layer is configured; passwords must be hashed (for example with BCrypt) before this is used for real logins.
- **Limited endpoints.** Only listing and creating missionaries is exposed. Update and delete, plus endpoints for donations, donors, regions, currencies, and the runway calculation, are still to come.
- **Currency rates are hardcoded** in `RunwayService` rather than read from the `Currency` entity, so rates can't be updated without a code change.
- **Input handling.** There is no request validation, and the runway calculation does not guard against a missing balance or a `currencyIndex` outside 0 to 3.
- **Money uses `Double`.** `BigDecimal` is the safer choice for currency.
- **Test coverage is minimal.** The runway and inflation math are good candidates for unit tests.

## Author

Ethan Hara
