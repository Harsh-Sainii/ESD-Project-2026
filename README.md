# Academic ERP: Compute Student Specialisation (Use Case 5.2)

ESD Mini Project, CSE 513-B · Harsh Saini (MT2026033)

> **5.2 Compute Student Specialisation.** An employee of the Admin department logs in and views the
> specialisations of all students, or filters them by domain, specialisation and other criteria.
> A student has a specialisation if the cumulative credits of their selected courses in that
> specialisation are **greater than 20**.

| Layer | Tech |
|---|---|
| Frontend | React 18 + Vite (`frontend/`) |
| Backend | Spring Boot 3.4, Spring Data JPA, Spring Security OAuth2 Client (`backend/`) |
| Database | MySQL 8 (`database/`) |
| Auth | Google OAuth 2.0 / OpenID Connect + role-based access (ADMIN, USER) |

Database design (class diagram, O-R mapping, scripts): [`docs/Database_Design_MT2026033.pdf`](docs/Database_Design_MT2026033.pdf)

---

## 1. Roles (RBAC)

Google only proves *who* you are. The **role comes from our database**, decided in `UserRoleService`:

| Google email found in… | Role | Can do |
|---|---|---|
| `employees`, department = **Admin** | `ADMIN` | See every student's specialisation, filter, open details, run **Compute & Save** |
| `students` | `USER` (normal user) | See **only their own** specialisation and courses |
| an employee of another department | rejected | Login fails with a clear message |
| not in the database | rejected | Login fails with "not registered" |

Use **two different Google accounts** for the demo: one admin, one student.

---

## 2. Setup

### 2.1 Database
```bash
mysql -u root -p < database/create_tables.sql
mysql -u root -p < database/alter_tables.sql
# EDIT the two login emails in insert_data.sql first (see top of the file)
mysql -u root -p < database/insert_data.sql
```

### 2.2 Google OAuth client (one time)
1. Open https://console.cloud.google.com → create or select a project.
2. **APIs & Services → OAuth consent screen**: set it up as External and add both of your Gmail accounts as **Test users**.
3. **APIs & Services → Credentials → Create credentials → OAuth client ID**
   - Application type: **Web application**
   - Authorised JavaScript origins: `http://localhost:5173`
   - Authorised redirect URIs: `http://localhost:8080/login/oauth2/code/google`
4. Copy the Client ID and Client secret.

### 2.3 Backend
```bash
cd backend
cp src/main/resources/secrets.properties.example src/main/resources/secrets.properties
# fill GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET, DB_USERNAME, DB_PASSWORD
mvn spring-boot:run          # http://localhost:8080
```
`secrets.properties` is git-ignored. Environment variables with the same names also work.

### 2.4 Frontend
```bash
cd frontend
npm install
npm run dev                  # http://localhost:5173
```
Open **http://localhost:5173** and click **Sign in with Google**.

### 2.5 Tests (optional, against the real DB with the sample data loaded)
```bash
cd backend
ERP_IT=true mvn test
```

---

## 3. How it works

```
React (5173) ──/api/*──► Vite proxy ──► Spring Boot (8080) ──► MySQL
     │                                       ▲
     └── "Sign in with Google" ──► /oauth2/authorization/google ──► Google ──► /login/oauth2/code/google
```

1. The login button navigates to Spring's `/oauth2/authorization/google`. Spring handles the whole OAuth flow.
2. After Google returns, `ErpOidcUserService` looks up the email and attaches `ROLE_ADMIN` or `ROLE_USER`.
   If the email is unknown, login is aborted and the user is redirected to `/login?error=<message>`.
3. A session cookie (`JSESSIONID`) identifies the user. React calls `GET /api/me` to find the role and picks the page.
4. `SecurityConfig` enforces `/api/admin/**` → ADMIN and `/api/student/**` → USER.
5. POST requests carry a CSRF token (`XSRF-TOKEN` cookie → `X-XSRF-TOKEN` header).

### The computation
One aggregation query (`StudentCourseRepository.sumCreditsBySpecialisation`):

```sql
SELECT sc.student_id, spc.specialisation_id, SUM(c.credits)
FROM student_courses sc
JOIN courses c                 ON c.course_id = sc.course_id
JOIN specialisation_course spc ON spc.course_id = c.course_id
GROUP BY sc.student_id, spc.specialisation_id;
```
`SpecialisationService` then marks a specialisation **earned** when `credits > credits_required (20)`.
A course can count towards several specialisations, so a student can earn more than one. The **primary** one
(most credits, ties → lower id) is stored in `students.specialisation` by **Compute & Save**.

Results are computed live on every request, so they are never stale. Compute & Save only persists the result for other modules (e.g. placements) to use.

---

## 4. API

| Method | Path | Role | Purpose |
|---|---|---|---|
| GET | `/api/me` | any logged-in user | Current user + role |
| POST | `/api/logout` | any logged-in user | Logout |
| GET | `/api/admin/domains` | ADMIN | Domain dropdown |
| GET | `/api/admin/specialisations` | ADMIN | Specialisation dropdown |
| GET | `/api/admin/students/specialisations?domainId=&specialisationId=&status=&search=` | ADMIN | Report with filters |
| GET | `/api/admin/students/{id}/specialisation` | ADMIN | Course-wise breakdown of one student |
| POST | `/api/admin/students/specialisations/compute` | ADMIN | Compute & save primary specialisation for all |
| GET | `/api/student/specialisation` | USER | Logged-in student's own breakdown |

`status` ∈ `ALL`, `SPECIALISED`, `NOT_SPECIALISED`.

---

## 5. Error handling (no expected error gives a 500)

Every error returns JSON `{ timestamp, status, error, message, path }`, and the UI shows `message`.

| Situation | Status | Where |
|---|---|---|
| Not logged in | 401 | `JsonSecurityErrorHandler.commence` |
| Student calls an admin API / missing CSRF token | 403 | `JsonSecurityErrorHandler.handle` |
| Google account not registered / non-admin employee | redirect to login with message | `UserRoleService`, failure handler in `SecurityConfig` |
| `domainId=abc`, `status=WRONG`, `/students/abc/...` | 400 | `MethodArgumentTypeMismatchException` |
| `domainId=-1`, search too long or with `' ; %` | 400 | Bean Validation (`@Positive`, `@Size`, `@Pattern`) |
| Specialisation filter + "Not specialised" together | 400 | `BadRequestException` in service |
| Unknown domain / specialisation / student id | 404 | `ResourceNotFoundException` |
| Unknown URL | 404 | `NoResourceFoundException` |
| MySQL down | 503 | `DataAccessException` / `CannotCreateTransactionException` |
| Backend down | "Cannot reach the server" | `frontend/src/api/client.js` |

---

## 6. Demo checklist

**Normal flow (admin):** login → all 12 students listed → filter Domain = M.Tech ECE → filter Specialisation = VLSI Systems
→ Status = Not specialised → search `MT2026005` (exactly 20 TS credits, so **not** specialised) → click a row for the breakdown
→ **Compute & Save** (the "Saved in DB" column fills in).

**Normal flow (student):** login with the student account → own credits per specialisation and course list.

**Exception flow:** pick a Specialisation together with Status "Not specialised" → error message; type `a'b` in search → validation
error; log in with an unregistered Gmail → "not registered" on the login page; stop MySQL and refresh → "database unavailable";
as the student, open `http://localhost:5173/api/admin/students/specialisations` → 403 JSON.

Sample data outcomes: Aarav, Rohan → Theory & Systems; Diya, Demo Student → Data Science; Meera → Networking &
Communication; Arjun → VLSI (22 credits: one 6-credit course). Kabir (TS) and Neha (NC) have **exactly 20**, so they are not
specialised. Vikram has no courses.

---

## 7. Where to change things (viva)

| Change | File(s) |
|---|---|
| The rule itself (e.g. `>=` instead of `>`) | `SpecialisationService.isEarned()` |
| Threshold per specialisation | `specialisation.credits_required` column (data only, no code change) |
| How the primary specialisation is chosen | `SpecialisationService.summarise()` |
| Which department is admin | `app.admin-department` in `application.properties` |
| Who gets which role | `security/UserRoleService.java` |
| URL → role rules | `config/SecurityConfig.java` |
| Add a new filter (e.g. graduation year) | `StudentRepository.findForReport` (query) → `SpecialisationService.getReport` → `AdminSpecialisationController.report` (`@RequestParam`) → `frontend/src/pages/AdminDashboard.jsx` (filter UI) → `api/client.js` |
| Add a field to the table | entity + `create_tables.sql`/`alter_tables.sql` → DTO record → mapper → React page |
| New error type | new exception class + `@ExceptionHandler` in `GlobalExceptionHandler` |
| Frontend API calls | `frontend/src/api/client.js` |

### Backend structure
```
com.iiitb.erp
├── config/        SecurityConfig, CsrfCookieFilter
├── controller/    AuthController, AdminSpecialisationController, StudentSpecialisationController
├── dto/           records returned by the API (entities are never returned directly)
├── entity/        JPA entities (one per table)
├── exception/     custom exceptions + GlobalExceptionHandler
├── mapper/        entity → DTO conversion
├── repository/    Spring Data JPA repositories + projection records
├── security/      AppRole, UserRoleService, ErpOidcUserService, JsonSecurityErrorHandler
└── service/       SpecialisationService (business logic), LookupService
```
