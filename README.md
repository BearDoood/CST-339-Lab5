# Album Application

Spring Boot app with a REST API for albums, a Thymeleaf interface for registration, login, and user administration, and Spring Security protecting both.

## Security

Browser pages use form login. The REST API accepts HTTP Basic, which Swagger and Postman send.

| Operation | USER | ADMIN |
|-----------|------|-------|
| GET (API) | yes | yes |
| POST, PUT, PATCH, DELETE (API) | no | yes |
| User administration page | no | yes |

Public: landing page, register, login, Swagger UI, and the OpenAPI docs. Swagger being public does not make the API public. API calls still need valid credentials.

Passwords are stored as BCrypt hashes. Registration always creates a USER. On startup the app creates the `users` table and the Chinook `album`, `artist`, and `track` tables if they are missing. It also sets the `admin` account from the `BOOTSTRAP_ADMIN_HASH` environment variable when there is no enabled administrator, or when the existing admin still has a plain text password. No passwords or hashes are committed.

## Albums API

`GET /api/albums` returns one page of albums, not the whole table. The body is a Spring Data page: `content` holds the albums and `totalElements` holds the full count.

| Parameter | Meaning | Default |
|-----------|---------|---------|
| `page` | page number, starting at 0 | 0 |
| `size` | albums per page | 20 |
| `sort` | an album field (`title`, `albumId`, `artistId`), add `,desc` to reverse | database order |
| `title` | optional, keeps albums whose title contains the text, ignoring case | all albums |

```
GET /api/albums
GET /api/albums?page=1&size=20
GET /api/albums?page=0&size=50&sort=title
GET /api/albums?sort=title,desc
GET /api/albums?title=love&page=0&size=20
```

`page=0&size=20&sort=title` is a top 20 by title, and `size=50` makes it a top 50. Sort has to name a real album field, so `sort=string` fails. With a title filter, `totalElements` is the number of matches, and a title with no matches gives an empty page, not an error.

### Album summaries

`GET /api/albums/summaries` is a read only query. Each row is an `AlbumSummary` record with `albumId`, `title`, `artistName`, and `trackCount`. The artist name comes from a join to the Chinook `Artist` table, and the track count is a `COUNT` over the `Track` table grouped by album. Albums with no tracks show a `trackCount` of 0. `AlbumDto` is still the message for create and update, and it still carries `artistId`. There is no artist API and no track API.

It takes the same `page` and `size` as the album list, and `sort` works with `title` or `albumId`. It sorts by title unless you say otherwise.

| Parameter | Meaning |
|-----------|---------|
| `artistName` | optional, keeps albums whose artist name contains the text, ignoring case |
| `title` | optional, keeps albums whose title contains the text, ignoring case |

```
GET /api/albums/summaries
GET /api/albums/summaries?page=1&size=20
GET /api/albums/summaries?artistName=ac/dc
GET /api/albums/summaries?artistName=black&title=album&page=0&size=10
```

The filters run inside the joined query, and `totalElements` counts the matching albums, not tracks.

## Run locally

1. Install Java 17 and Maven, and start PostgreSQL.
2. In PowerShell, from this folder, run `powershell -ExecutionPolicy Bypass -File .\run.ps1`. It asks for the database URL, username, password, and the instructor BCrypt hash, runs the tests, and starts the app.
3. Open `http://localhost:8080` and log in as `admin` with `password`. You are asked to change it.

To set the values yourself instead:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/chinook"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "yourpassword"
$env:BOOTSTRAP_ADMIN_HASH = "the instructor hash"
mvn spring-boot:run
```

## Tests

`mvn test` runs the security tests against an in memory H2 database, so no real credentials are needed.

## Deploy

Build the image with the included `Dockerfile`. On the hosting platform set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `BOOTSTRAP_ADMIN_HASH` as environment variables. Do not commit them. The tables and admin account are created when the app starts. Confirm the `users` table holds BCrypt hashes.
