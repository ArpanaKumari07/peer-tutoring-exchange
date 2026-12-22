# Peer Tutoring Exchange - Lab 02

A Spring Boot REST API for a directory of tutors and their tutoring offers.

- **TutorProfile** - name, contact email (unique), bio and subject tags
- **TutoringOffer** - title, description (topic and learner level), topic tags and the tutor who owns it

One profile can own many offers. Every offer must belong to an existing profile.

Built with Java 17+, Spring Boot 4.1.2, Spring Data JPA, H2 / PostgreSQL and Maven.

## Setup

You only need JDK 17 or newer. The Maven wrapper is included.

| Task | Windows | Linux / macOS |
|---|---|---|
| Run the app | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |
| Run the tests | `.\mvnw.cmd test` | `./mvnw test` |

The API starts at `http://localhost:8080`.

## Database

**H2 (default).** Nothing to install. Data is saved in the file `data/peertutoring.mv.db`, so records
are still there after a restart. Stop the app and delete the `data` folder to start fresh.

**PostgreSQL (optional).** Create the database once, then start the app with the `postgres` profile:

```
psql -U postgres -c "CREATE DATABASE peertutoring"
```

```
# Windows PowerShell
$env:DB_PASSWORD="your-password"
$env:SPRING_PROFILES_ACTIVE="postgres"
.\mvnw.cmd spring-boot:run

# Linux / macOS
DB_PASSWORD=your-password SPRING_PROFILES_ACTIVE=postgres ./mvnw spring-boot:run
```

`DB_URL` and `DB_USERNAME` can be set the same way. The defaults are
`jdbc:postgresql://localhost:5432/peertutoring` and `postgres`.

Hibernate creates the tables (`ddl-auto=update`): `tutor_profiles`, `tutor_profile_tags`,
`tutoring_offers` and `tutoring_offer_tags`. `tutoring_offers.owner_id` is a foreign key to `tutor_profiles`.

## Endpoints

| Method | Path | Action |
|---|---|---|
| POST | `/api/profiles` | create a profile |
| GET | `/api/profiles` | list all profiles |
| GET | `/api/profiles/{id}` | get one profile |
| PUT | `/api/profiles/{id}` | replace a profile |
| PATCH | `/api/profiles/{id}` | change some fields |
| GET | `/api/profiles/search?tag=java` | find profiles by tag |
| POST | `/api/listings` | create an offer |
| GET | `/api/listings` | list all offers |
| GET | `/api/listings/{id}` | get one offer |
| PUT | `/api/listings/{id}` | replace an offer |
| PATCH | `/api/listings/{id}` | change some fields |
| GET | `/api/listings/search?tag=collections` | find offers by tag |
| GET | `/api/listings/by-owner/{ownerId}` | offers of one tutor |

| Status | When |
|---|---|
| 200 | successful read or update (no matches gives `[]`) |
| 201 | record created |
| 400 | invalid input: missing or blank field, bad email, bad JSON, non-number id, blank tag search |
| 404 | the record or the owner does not exist |
| 409 | the contact email is already used by another profile |

### Example

`POST /api/profiles`

```json
{
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "tags": ["java"]
}
```

Response `201`

```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "tags": ["java"]
}
```

`POST /api/listings`

```json
{
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "tags": ["collections"],
  "ownerId": 1
}
```

Then `GET /api/profiles/search?tag=JAVA` finds Asha, `GET /api/listings/search?tag=collections` finds the
offer, and `GET /api/listings/by-owner/1` finds the offer through its owner.

`PATCH /api/profiles/1` with `{"bio": "Teaches Java and Spring"}` changes only the bio.

Example error, `GET /api/profiles/77`:

```json
{
  "timestamp": "2026-12-21T21:07:32.534Z",
  "status": 404,
  "error": "Not Found",
  "message": "Tutor profile 77 not found",
  "path": "/api/profiles/77"
}
```

## DTO decisions

- Each resource has separate Create, Replace, Patch and Response DTOs. Entities are never returned by a controller.
- **Create and Replace (PUT)** need every editable field. A missing field gives 400, so PUT cannot
  clear a field by accident.
- **Patch** fields are all optional. **An explicit `null` is treated the same as a missing field: it is not
  changed.** No field in this app is allowed to be empty, so there is never a reason to set one to null.
  Blank text or an empty tag list in a PATCH gives 400.
- `id` is only in the Response DTO. If a client sends an `id` in the body, it is ignored.
- An offer response contains `ownerId`, not the whole profile. PUT and PATCH may move an offer to another
  existing profile.
- Emails are saved in lower case, so `ASHA@example.test` and `asha@example.test` count as the same email.
  A unique constraint in the database also protects against two requests at the same time.
- Every record has at least one tag. Spaces around a tag and repeated tags are removed.
- Tag search matches the complete tag and ignores case: `JAVA` finds `java`, but `java` does not find `javascript`.

## Verification results

| Check | Result |
|---|---|
| Integration tests (`PeerTutoringExchangeApplicationTests`) | 13 of 13 pass |
| Postman collection on H2 | 27 requests, 46 checks, 0 failed |
| Postman collection on PostgreSQL 16 | 27 requests, 46 checks, 0 failed |
| Restart the app and read the data again (H2 and PostgreSQL) | same records returned |
| 8 requests creating the same email at the same time | one 201, seven 409 |
| PATCH one field, or send explicit null | all other fields stay the same |

**Postman:** import `postman/PeerTutoringExchange.postman_collection.json`, start the app, and run the whole
collection from top to bottom. It can be run again on the same database.

**Restart check:** create a record, stop the app with Ctrl+C, start it again, and call `GET /api/profiles`.

## Project structure

```
src/main/java/edu/sst/peertutoringexchange
  controller   TutorProfileController, TutoringOfferController
  service      TutorProfileService, TutoringOfferService, TagCleaner
  repository   TutorProfileRepository, TutoringOfferRepository
  entity       TutorProfile, TutoringOffer
  dto          Create / Replace / Patch / Response for both resources
```

Authentication, pagination, a global error handler, slots and bookings are not part of Lab 02.
