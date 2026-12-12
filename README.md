# ItinerarySync Backend API

A RESTful Spring Boot backend service for **ItinerarySync**, designed to provide cloud persistence, relational itinerary management, and domain validation for the [ItinerarySync Android Client](https://github.com/BoyleJonathan23/ItinerarySync).

---

## Tech Stack

* **Language & Framework:** Java 17+, Spring Boot (Spring Web, Spring Data JPA)
* **Database:** PostgreSQL (Production / Local) · H2 In-Memory Database (Test Suite)
* **Build Tool:** Apache Maven (`./mvnw`)
* **Testing:** JUnit 5, Mockito, Spring `@WebMvcTest` & `MockMvc`

---

## Architecture & Domain Model

The API follows a layered architecture (`Controller` → `Service` → `Repository` → `PostgreSQL`) with centralized exception handling (`@RestControllerAdvice`) that maps domain validation and lookup failures to standard HTTP status codes (`400 Bad Request`, `404 Not Found`).

* **Vacation** (`1` → `Many` **Excursion**): Stores trip title, lodging/hotel, start date, and end date.
* **Excursion** (`Many` → `1` **Vacation**): Stores activity title and scheduled excursion date linked to a parent vacation.

---

## REST API Endpoints

### Vacations

| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/vacations` | Retrieve all vacations (supports optional `?search=` filtering) | `200 OK` |
| `GET` | `/api/vacations/{id}` | Retrieve a single vacation by ID | `200 OK` |
| `POST` | `/api/vacations` | Create a new vacation | `201 Created` |
| `PUT` | `/api/vacations/{id}` | Update an existing vacation | `200 OK` |
| `DELETE` | `/api/vacations/{id}` | Delete a vacation by ID | `204 No Content` |

### Excursions

| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/vacations/{vacationId}/excursions` | Retrieve all excursions for a specific vacation | `200 OK` |
| `POST` | `/api/vacations/{vacationId}/excursions` | Create a new excursion under a parent vacation | `201 Created` |
| `PUT` | `/api/excursions/{id}` | Update an existing excursion | `200 OK` |
| `DELETE` | `/api/excursions/{id}` | Delete an excursion by ID | `204 No Content` |

---

## Business & Validation Rules

All date integrity and relational rules are enforced in the service layer before database persistence:

1. **Chronological Vacation Dates:** A vacation's end date cannot precede its start date (`InvalidItineraryException` → `400 Bad Request`).
2. **Excursion Date Boundaries:** When creating or updating an excursion, its date must fall inclusively within its parent vacation's `startDate` and `endDate` (`InvalidItineraryException` → `400 Bad Request`).
3. **Vacation Rescheduling Guardrail:** Updating a vacation's date range is rejected if any existing associated excursion would fall outside the new start or end dates (`InvalidItineraryException` → `400 Bad Request`).
4. **Referential Deletion Protection:** Deleting a vacation is blocked while associated excursions still exist (`InvalidItineraryException` → `400 Bad Request`).
5. **Missing Resource Handling:** Requesting, updating, or deleting a non-existent vacation or excursion ID throws `ResourceNotFoundException` (`404 Not Found`).

---

## Getting Started

### Prerequisites
* Java 17 or higher
* PostgreSQL 14+ running locally (default port `5432`)

### Environment Configuration
Configure the following environment variables (or set them in your IDE Run Configuration) before starting the server:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/itinerarysync_db
export DB_USERNAME=postgres
export DB_PASSWORD=your_local_password