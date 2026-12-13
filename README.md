# DevConnect — Lab 01 (Group B)

Spring Boot Lab 01: complete the **Developer** and **Project** modules end to end
(controller → service → repository → PostgreSQL) with DTOs at the API boundary.

- **Group:** B (starter: `ayushsharmasst/DevConnectGroupB`)
- **Student:** Rakshita R
- **Stack:** Java 17, Spring Boot 4.1.2, Spring Data JPA (Hibernate), PostgreSQL

## Setup

### 1. Database (PostgreSQL, one time)

```sql
-- psql postgres
CREATE USER devconnect_b WITH PASSWORD 'your-password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```

Tables are created by Hibernate (`ddl-auto=update`). On first start, `SkillSeeder`
inserts 8 skills if the `skills` table is empty (`GET /api/v1/skills` shows their IDs).

### 2. Credentials (not committed)

```bash
cp db-secrets.properties.example db-secrets.properties   # git-ignored
# edit it: spring.datasource.password=your-password
```

Or export `DB_PASSWORD` (and optionally `DB_URL`, `DB_USERNAME`) instead.

### 3. Run

```bash
./mvnw spring-boot:run
curl http://localhost:8080/health
```

## Project structure

```
controller/   DeveloperController, ProjectController, SkillController, HealthController
dto/          developer/*, project/*, skill/*   (request + response contracts)
mapper/       DeveloperMapper, ProjectMapper, SkillMapper   (entity -> DTO)
service/      interfaces + Impl/ (business rules, DTO <-> entity, duplicate checks)
repository/   DeveloperRepository, ProjectRepository, SkillRepository
model/        JPA entities (Developer, Project, ProjectMember, Skill, enums)
exception/    ResourceNotFound (404), DuplicateResource (409), BadRequest (400)
config/       SkillSeeder
```

Controllers only take and return DTOs and call the service. Services map DTOs to entities.
Repositories work on entities.

## Endpoints

| Method | Path | Success | Errors |
|---|---|---|---|
| GET | `/api/v1/developers` | 200 list (`[]` if none) | |
| GET | `/api/v1/developers/{id}` | 200 | 404 |
| GET | `/api/v1/developers/search?skill=Java` | 200 list (`[]` if no match) | 400 blank skill |
| POST | `/api/v1/developers` | 201 + `Location` | 400, 404 unknown skillId, 409 |
| PUT | `/api/v1/developers/{id}` | 200 | 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | 200 | 400, 404, 409 |
| GET | `/api/v1/projects` | 200 list | |
| GET | `/api/v1/projects/{id}` | 200 | 404 |
| GET | `/api/v1/projects/search?skill=Java` | 200 list | 400 blank skill |
| GET | `/api/v1/projects/developer/{developerId}` | 200 list | 404 unknown developer |
| POST | `/api/v1/projects` | 201 + `Location` | 400, 404 unknown owner/skill, 409 |
| PUT | `/api/v1/projects/{id}` | 200 | 400, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | 200 | 400, 404, 409 |
| GET | `/api/v1/skills` | 200 list (helper) | |

Error bodies are Spring's default JSON (`status`, `error`, `message`, `path`). The `message` is included
through `server.error.include-message=always`.

## DTO contracts

### Developer

**CreateDeveloperRequestDTO** (POST) and **UpdateDeveloperRequestDTO** (PUT) have the same fields:

| Field | Type | Rules |
|---|---|---|
| name | string | required, 2–100 chars |
| email | string | required, valid email, unique (stored lower-case) |
| phoneNumber | string | required, unique |
| bio | string | required, ≤ 2000 |
| city | string | optional |
| yearsOfExperience | number | optional, 0–60 |
| gitHubUrl | string | optional, unique |
| linkedInUrl | string | optional, unique |
| skillIds | number[] | optional, every ID must exist |

The two are separate classes because they mean different things. A **PUT** is a full replacement, so
any optional field you leave out is **cleared**. Leaving out `skillIds` means "no skills".

**PatchDeveloperRequestDTO** (PATCH) has the same fields, all optional:

- A field you leave out stays **unchanged**.
- A field sent as **explicit `null`** also stays **unchanged**. Jackson can't tell "missing" from
  `null`, so `null` never clears a field. To clear an optional field, use PUT.
- A field sent as a blank string (`""`) returns **400**.
- Sending `skillIds` **replaces** the whole skill list. `[]` removes all skills.

**DeveloperResponseDTO** has `id, name, email, phoneNumber, bio, city, yearsOfExperience, gitHubUrl,
linkedInUrl, skills[{id,name,category}], createdAt, updatedAt`. Projects are not nested in it, so the
JSON can't loop back on itself; use `/api/v1/projects/developer/{id}` for those.

### Project

| Field | Create (POST) | Update (PUT) | Patch (PATCH) |
|---|---|---|---|
| title | required | required | optional |
| description | required | required | optional |
| status (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`) | optional, default `OPEN` | required | optional |
| ownerId | required, must exist | — | — |
| skillIds (tech stack) | optional | optional (missing = empty) | optional (sent = replace) |

- The owner is set when the project is created and **can't be changed** by PUT or PATCH.
- On create, the owner is also added to `project_members` with role `OWNER`.
- PATCH handles `null` the same way as for developers: a missing or `null` field stays unchanged.

**ProjectResponseDTO** has `id, title, description, status, owner{id,name,email},
techStack[{id,name,category}], members[{developerId,name,role,joinedAt}], createdAt, updatedAt`.

### Server-controlled fields

The client never sends `id`, `createdAt` or `updatedAt`. Updates keep the ID and `createdAt`, and set
`updatedAt` to the current time.

## Business rules

- **Developer duplicates (409):** email (case-insensitive), phone number, GitHub URL or LinkedIn URL
  already used by *another* developer.
- **Project duplicates (409):** the same owner already has a project with that title (case-insensitive).
- **Related IDs:** `ownerId` and `skillIds` are looked up through their repositories before they're
  assigned. An unknown ID returns 404.
- **Skill search:** case-insensitive exact match on the skill name. It uses JPQL with `JOIN` and
  `DISTINCT`, so a record never appears twice.
- **Projects by developer:** returns projects the developer **owns** *or* is a **member** of. It uses
  JPQL with `LEFT JOIN p.members` and `DISTINCT`.

## Model change from the starter

The Group B `Project` entity had no link to skills, so a project skill search had nothing to query.
I added `Project.techStack` as a `@ManyToMany` to `Skill` (join table `project_skills`), the same way
the Group C starter does it.

Other entity fixes:
- `Developer.setSkills` used to **append** to the list, so a PUT could never remove a skill. It now
  replaces the list.
- I added the missing getters and setters to `Project`.
- I removed the broken native query `existsByEmailOrPhoneNumber`.

## Postman

`DevConnect_Lab01.postman_collection.json` has every request. Import it and run it top to bottom on a
fresh database. The create requests save the new IDs into collection variables, and each request checks
the expected status. I did my own checks with `curl` (the Postman app would not load on my laptop), using
the same requests and the same expected statuses.

## Verification checklist

- [x] App starts and connects to PostgreSQL; `/health` responds
- [x] Create + get developer; create + get project
- [x] List developers / projects
- [x] PUT developer: optional fields left out are cleared; skills replaced
- [x] PATCH developer: only the sent fields change (compare with the GET before)
- [x] PUT / PATCH project; owner and `createdAt` unchanged
- [x] Skill search with a matching skill (`java`) and a non-matching one (`Rust` → `[]`) for both modules
- [x] Projects by developer (owner and member), plus an unknown developer → 404
- [x] Unknown IDs → 404; duplicate email / duplicate project title → 409
- [x] Restart the app → the data is still there (checked with `GET /api/v1/developers` after stopping and starting the app)
- [x] Response JSON has no nested entity graphs and no unexpected fields

## Not included (out of scope for Lab 01)

Global exception handler, authentication, pagination, and DELETE endpoints. Basic Bean Validation
annotations are on the request DTOs (with `@Valid`), but they aren't the focus of this lab.
