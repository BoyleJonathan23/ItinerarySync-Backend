## 🚀 Live Deployment (Render + Neon PostgreSQL)

> **Android Client:** This API powers the offline-first ItinerarySync Android app (Java, Room, Retrofit) — view the mobile client repository here: **[ItinerarySync](https://github.com/BoyleJonathan23/ItinerarySync)**


This Spring Boot 3 REST API is containerized with a multi-stage **Dockerfile** and deployed on **Render**, connected over SSL to a **Neon Serverless PostgreSQL** database.

* **Live API URL:** `https://<your-render-url>.onrender.com`
* **Health / Data Check:** `GET https://<your-render-url>.onrender.com/api/vacations`

> **Cold Starts:** Hosted on Render's Free tier, so the initial request after 15 minutes of inactivity may take ~30–60 seconds to wake the service.

### Environment Variables

The application is configured via environment variables (no hardcoded credentials):

| Variable | Description | Example |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | Neon JDBC URL with SSL enforced | `jdbc:postgresql://<host>/<db>?sslmode=require` |
| `SPRING_DATASOURCE_USERNAME` | PostgreSQL role name | `neondb_owner` |
| `SPRING_DATASOURCE_PASSWORD` | PostgreSQL password | `********` |
| `PORT` | HTTP server port (bound by Render) | `8081` |

### Docker Build & Run (Local)

```bash
docker build -t itinerarysync-backend .
docker run -p 8081:8081 \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://<host>/<db>?sslmode=require" \
  -e SPRING_DATASOURCE_USERNAME="<user>" \
  -e SPRING_DATASOURCE_PASSWORD="<password>" \
  itinerarysync-backend
