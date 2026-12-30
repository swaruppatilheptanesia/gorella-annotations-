# GoRealla

| Folder | What it is |
|---|---|
| [`gorealla-vue`](gorealla-vue) | Vue 3 / Quasar frontend, with the Capacitor Android project in `android/` |
| [`gorealla-eclipse`](gorealla-eclipse) | Spring Boot 3.5 backend (Java 21, MySQL) |

## Backend

Database scripts are in `gorealla-eclipse/database`. Numbered files run in order; `views/` and `scripts/` hold supporting SQL, and `archive/` holds superseded triggers.

Credentials are not in this repository. Supply these before starting:

| Setting | Notes |
|---|---|
| `DB_PASSWORD` | MySQL password. The URL and username are in `application.properties` |
| `JWT_SECRET` | Long random string used to sign tokens |
| `OPENAI_API_KEY` | Needed for the AI sales features |
| `src/main/resources/firebase-config.json` | Firebase service account file. Ignored by git |

The users in `03.gorealladb-inserts.sql` are placeholders. Replace `REPLACE_WITH_BCRYPT_HASH` with real password hashes before running it.

```bash
cd gorealla-eclipse
./mvnw spring-boot:run
```

The server listens on port 8090 unless `SERVER_PORT` is set.

## Frontend

```bash
cd gorealla-vue
npm install
npm run dev
```

The API address is `API_BASE_URL` in `src/constants/api.constants.js`.
