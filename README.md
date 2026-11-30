# Health Care Copilot

Local full-stack healthcare application with role-based portals for patients, doctors, and administrators.

## Active applications

| Application | Directory | Local address |
| --- | --- | --- |
| React frontend | `frontend/HealthCare-Frontend` | `http://localhost:5173` |
| Spring Boot backend | `backend` | `http://localhost:8080` |
| MySQL database | MySQL Server | `localhost:3306/health_app_db` |

Use the frontend and backend directories above for development. The backend provides the REST API, while MySQL Workbench is used to view and manage the database.

## Prerequisites

- Node.js 18 or later
- Java 17 or later
- Maven 3.9 or later
- MySQL 8

## Database setup

Create the database once in MySQL Workbench:

```sql
CREATE DATABASE health_app_db;
```

Update the MySQL connection details in `backend/src/main/resources/application.properties` if your local MySQL username, password, host, or port differs.

## Start the backend

Open PowerShell in the backend directory:

```powershell
cd C:\Users\heama\OneDrive\Desktop\In-progress\Health-Care\backend
$env:APP_JWT_SECRET = "your-base64-encoded-32-byte-secret"
C:\Maven\apache-maven-3.9.11\bin\mvn.cmd spring-boot:run
```

Generate a local secret if you do not already have one:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

Keep the same secret while developing. Restarting the backend with a different secret invalidates existing browser sessions.

The backend is ready when the terminal shows `Tomcat started on port 8080`.

## Start the frontend

Open a second PowerShell window:

```powershell
cd
npm install
npm run dev
```

Open `http://localhost:5173` in the browser. The frontend calls `http://localhost:8080` by default. To change that URL, create `frontend/HealthCare-Frontend/.env.local`:

```env
VITE_API_BASE_URL=http://localhost:8080
```

## Roles and account flow

- **Admin:** configured in `application.properties`; can approve doctor registrations and manage patients.
- **Patient:** registers directly, then can sign in and use the patient dashboard.
- **Doctor:** registers directly, then must be approved by an admin before sign-in.

Public registration accepts only patient and doctor roles. Role names are used instead of database IDs, so a local database with different generated IDs still registers the correct account type.

## Useful local URLs

- Frontend: `http://localhost:5173`
- Backend API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Project structure

```text
backend/
  src/main/java/       Spring controllers, services, repositories, JWT security
  src/main/resources/  Application and database seed configuration

frontend/HealthCare-Frontend/
  src/API/             Shared Axios client
  src/Services/        API calls grouped by domain
  src/Components/      Landing pages and role dashboards
  src/store/           Redux slices and state
```

## Development notes

- Stop a running app with `Ctrl + C` in its terminal.
- After authentication changes, hard refresh the browser with `Ctrl + Shift + R`.
- Build output and dependencies are ignored by Git. Run `npm install` again if `node_modules` is removed.
