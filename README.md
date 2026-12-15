#### Spring Boot Backend `README.md`
In your Spring Boot repository, add a concise `README.md` documenting the API contract, domain validation, and local setup:

# ItinerarySync Backend API

> **Companion Android App:** [ItinerarySync Android Client (Java + Room + Retrofit)](https://github.com/BoyleJonathan23/ItinerarySync)

RESTful backend built with **Java, Spring Boot, Spring Data JPA, and PostgreSQL** powering cloud persistence and synchronization for the ItinerarySync Android client.

```markdown
# ItinerarySync Backend API

RESTful backend built with **Java, Spring Boot, Spring Data JPA, and PostgreSQL** powering cloud persistence and synchronization for the ItinerarySync Android client.

## Key Features & Architecture
* **Layered Architecture:** Clean separation between REST controllers, transactional service logic, JPA repositories, and DTOs.
* **Domain Integrity Enforcement:** Prevents deletion of parent vacations that still have active child excursions (`InvalidItineraryException` mapped to `HTTP 400 Bad Request`), maintaining strict validation parity with the Android client.
* **Endpoints:**
  * `GET /api/vacations` — Retrieve all vacations
  * `POST /api/vacations` — Create a new vacation
  * `PUT /api/vacations/{id}` — Update an existing vacation
  * `DELETE /api/vacations/{id}` — Delete a vacation (requires 0 attached excursions)
  * `GET /api/vacations/{vacationId}/excursions` — Retrieve excursions for a vacation
  * `POST /api/vacations/{vacationId}/excursions` — Create an excursion under a vacation
  * `PUT /api/excursions/{id}` — Update an excursion
  * `DELETE /api/excursions/{id}` — Delete an excursion

## Local Setup
1. Create a PostgreSQL database named `itinerary_sync` (or match your `application.properties` datasource URL).
2. Configure `spring.datasource.username` and `spring.datasource.password` in `src/main/resources/application.properties` (or via environment variables).
3. Run the application on port `8081`:
   ```bash
   ./mvnw spring-boot:run