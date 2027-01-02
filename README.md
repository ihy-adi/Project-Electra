# Project Electra

A website to record your electronic parts and projects, and see what you can build with what you own.

**Status:** it runs on your own computer. It is not online yet.

## Features

- **Parts:** search a ready-made catalogue, tick what you own and set quantities
- **Missing parts:** suggest one, and an admin approves it, links it to an existing part or rejects it
- **Projects:** record what you have built, with a description, parts and photos
- **Share by link:** anyone with the link can see that one project, until you switch the link off
- **What next?** Projects you can build now, or are one or two kinds of part short of
- **I want to build…** Describe an idea, and AI suggests a build based on a built-in set of starter projects, marking the parts you own
- **Accounts:** sign-up needs an invite code, and the first account becomes the admin

**Planned:**

- Questions answered from a PDF datasheet, with page numbers
- Public profiles, friends, comments and a feed, on the Globe page

## Built with

- **Backend:** Java 21, Spring Boot, Spring Security, PostgreSQL, Flyway
- **AI:** LangChain4j, Pinecone, Gemini, and an embedding model that runs inside the app
- **Frontend:** React, TypeScript, Vite
- **Tests and CI:** JUnit, Testcontainers, GitHub Actions, and Python with LangChain to score the AI search

## How the AI works

"I want to build…" uses retrieval-augmented generation (RAG):

1. The app turns your request into numbers that represent its meaning.
2. Pinecone finds the starter projects with the closest meaning.
3. Gemini writes an answer from those projects.
4. The app checks PostgreSQL to mark which parts you own.

## Run it

You need Java 21, Node.js 24 and Docker.

1. Create your settings file:

   ```bash
   cp .env.example .env
   ```

   In `.env`, set `POSTGRES_PASSWORD` and `ELECTRA_INVITE_CODE` to values you choose. Without an invite code, sign-up is closed.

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

Open http://localhost:5173 and sign up with your invite code. To check the backend, open http://localhost:8080/actuator/health.

Photos are saved in `~/.electra/photos`. To use another folder, set `ELECTRA_PHOTO_FOLDER` in `.env`.

### Turn on the AI

"I want to build…" is off by default, and everything else works without it. To turn it on, set these in `.env` and restart the backend:

- `ELECTRA_AI_ENABLED=true`
- `PINECONE_API_KEY`, from [Pinecone](https://app.pinecone.io)
- `GEMINI_API_KEY`, from [Google AI Studio](https://aistudio.google.com)

The app creates its Pinecone index the first time.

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

To score the AI search, turn on the AI and start the backend once, so that the projects are in Pinecone. Then:

```bash
cd evals
python3 -m venv .venv
.venv/bin/pip install -r requirements.txt
.venv/bin/python score_requests.py
```

## Layout

| Folder | Holds |
|---|---|
| `backend/` | Spring Boot application and database migrations |
| `frontend/` | React application |
| `evals/` | Python scripts that score the AI search |
| `.github/` | Automatic checks and dependency updates |
