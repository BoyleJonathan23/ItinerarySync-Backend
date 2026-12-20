## 🚀 Live Deployment (Render + Neon PostgreSQL)

![Java](https://img.shields.io/badge/Java_17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Neon](https://img.shields.io/badge/Neon_DB-00E599?style=for-the-badge&logo=neon&logoColor=black)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
[![Live on Render](https://img.shields.io/badge/Live_on_Render-46E3B7?style=for-the-badge&logo=render&logoColor=black)](https://<your-render-url>.onrender.com/api/vacations)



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
