# Project Electra

A website to record your electronic parts and projects, and see what you can build with what you own.

**Status:** early development. The backend, database and frontend start, but there are no features yet.

## Planned features

- **My parts:** the components you own, with quantities
- **My projects:** what you have built, or want to build, and the parts each needs
- **What can I make?** Projects you can build now, or are one or two parts short of
- **Ask a datasheet:** questions answered from a PDF datasheet, with page numbers

## Built with

- **Backend:** Java 21, Spring Boot, PostgreSQL, Flyway
- **Frontend:** React, TypeScript, Vite
- **Tests and CI:** JUnit, Testcontainers, GitHub Actions

## Run it

You need Java 21, Node.js 24 and Docker.

1. Create your settings file, then set a password in it:

   ```bash
   cp .env.example .env
   ```

2. Start PostgreSQL:

   ```bash
   docker compose up -d
   ```

3. Start the backend:

   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```

4. In a second terminal, start the frontend:

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

Open http://localhost:5173. To check the backend, open http://localhost:8080/actuator/health.

## Test it

The backend tests start their own temporary PostgreSQL, so Docker must be running.

```bash
cd backend
./mvnw verify
```

```bash
cd frontend
npm run lint
npm run build
```

## Layout

| Folder | Holds |
|---|---|
| `backend/` | Spring Boot application and database migrations |
| `frontend/` | React application |
| `.github/` | Automatic checks and dependency updates |
