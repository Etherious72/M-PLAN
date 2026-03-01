# M-PLAN Backend

Spring Boot 2.7 + SQLite backend for M-PLAN frontend.

## API

- `GET /api/user`
- `POST /api/user/usage`
- `GET /api/tasks`
- `POST /api/tasks`
- `POST /api/tasks/{id}/complete`
- `DELETE /api/tasks/{id}`

## Run

1. Install Maven.
2. In `backend` run:

```bash
mvn spring-boot:run
```

Service runs on `http://127.0.0.1:8080`.
