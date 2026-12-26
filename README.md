# API Mock Hub

A lightweight web application that enables QA Engineers to create, deploy and manage Mock REST APIs using OpenAPI definitions and configurable response data — without writing any code.

**Goal:** Allow QA Engineers to create and deploy Mock APIs within 5 minutes.

## Technology Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 21 (LTS), Spring Boot 3.4, Maven |
| Frontend | React 18, TypeScript, Vite, Material UI 6 |
| Data | Excel (Apache POI), CSV (Commons CSV), JSON (Jackson) |
| Parser | Swagger Parser (OpenAPI 3.x) |
| Test Data | DataFaker |
| Storage | Local File System |

## Prerequisites

- JDK 21 (Eclipse Temurin recommended)
- Apache Maven 3.9+
- Node.js 20 LTS
- npm 10+

## Setup & Run

### Backend

```bash
cd backend
mvn spring-boot:run
```

Backend starts on: http://localhost:8080

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend starts on: http://localhost:3000

The frontend proxies API requests to the backend automatically.

## Project Structure

```
api-mock-hub/
├── backend/
│   └── src/main/java/com/apimockhub/
│       ├── config/           # CORS, web configuration
│       ├── constant/         # Application constants
│       ├── controller/       # REST API controllers
│       │   ├── ImportController        POST /api/projects/import
│       │   ├── ProjectController       CRUD /api/projects
│       │   ├── ResponseDataController  /api/projects/{id}/response-data
│       │   ├── DeploymentController    /api/projects/{id}/start|stop|deploy
│       │   └── TestDataController      /api/projects/{id}/generate-test-data
│       ├── dto/              # Request/response objects
│       ├── engine/           # Mock runtime engine
│       │   ├── MockController          Catch-all /mock/**
│       │   ├── MockEngineService       Orchestrator
│       │   ├── MockRegistry            In-memory project registry
│       │   ├── RequestMatcher          URL pattern matching
│       │   ├── LookupResolver          Extracts lookup values
│       │   └── ResponseLoader          Reads response data from disk
│       ├── exception/        # Global error handling
│       ├── model/            # Domain models (MockProject, enums)
│       ├── parser/           # OpenAPI specification parser
│       ├── service/          # Business services
│       │   ├── ImportService           File upload + parsing
│       │   ├── ProjectService          Project CRUD + workspace
│       │   ├── ResponseDataService     File upload/list/delete
│       │   ├── TestDataService         Test data generation
│       │   └── TestDataGenerator       DataFaker encapsulation
│       ├── storage/          # Shared file writers
│       │   ├── ExcelWriter
│       │   ├── CsvWriter
│       │   └── JsonWriter
│       └── workspace/        # File system management
│           ├── WorkspaceManager
│           └── WorkspaceException
├── frontend/
│   └── src/
│       ├── api/              # Backend API clients
│       ├── components/       # Reusable UI components
│       ├── pages/            # Application pages
│       └── types/            # TypeScript interfaces
└── docs/                     # Product documentation
```

## Workspace Layout

Each project creates this folder structure:

```
~/api-mock-hub-workspace/
└── {project-uuid}/
    ├── openapi/
    │   └── openapi.yaml          # Uploaded OpenAPI specification
    ├── responses/
    │   ├── data.xlsx             # Excel response data (EXCEL projects)
    │   ├── data.csv              # CSV response data (CSV projects)
    │   ├── 1001.json             # JSON files (JSON Repository projects)
    │   ├── 1002.json
    │   └── ...
    └── mock-config.json          # Project configuration
```

## API Quick Reference

### Management APIs (used by UI)

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/projects/import` | Upload & parse OpenAPI spec |
| POST | `/api/projects` | Create project |
| GET | `/api/projects` | List all projects |
| GET | `/api/projects/{id}` | Get project details |
| PUT | `/api/projects/{id}` | Update project |
| DELETE | `/api/projects/{id}` | Delete project |
| POST | `/api/projects/{id}/duplicate` | Duplicate project |
| POST | `/api/projects/{id}/response-data` | Upload response files |
| GET | `/api/projects/{id}/response-data` | List response files |
| DELETE | `/api/projects/{id}/response-data/{file}` | Delete response file |
| POST | `/api/projects/{id}/deploy` | Deploy (start) mock |
| POST | `/api/projects/{id}/start` | Start mock |
| POST | `/api/projects/{id}/stop` | Stop mock |
| POST | `/api/projects/{id}/generate-test-data` | Generate sample data |

### Mock Runtime APIs (auto-generated)

```
GET    /mock/{project-key}/customers/1001
POST   /mock/{project-key}/orders
PUT    /mock/{project-key}/orders/5001
DELETE /mock/{project-key}/customers/1001
```

## Usage Example

1. Upload an OpenAPI 3.x specification file
2. Review detected endpoints and select which ones to mock
3. Choose a response source (Excel, CSV, or JSON Repository)
4. Select the lookup field (e.g., `customerId`)
5. Create the project
6. Generate sample test data (or upload your own response files)
7. Start the mock server
8. Call the mock API: `GET http://localhost:8080/mock/customer-api/customers/1001`

## Lookup Resolution

When a mock request arrives, the engine resolves the lookup value from:

1. **Path parameters** (e.g., `/customers/{customerId}` → `1001`)
2. **Query parameters** (e.g., `?customerId=1001`)
3. **JSON request body** (e.g., `{"customerId": "1001"}` in POST/PUT)

The matched value is used to find the corresponding response data.

If no lookup value is provided on a `GET` or `POST` request (e.g., `GET /customers` or `POST /customers` with an empty body or `{}`), the engine returns all records from the configured Excel, CSV, or JSON Repository as a JSON array.

## Response Sources

| Source | File Format | Lookup Method |
|--------|------------|---------------|
| Excel | Single `.xlsx` file with header row | Match lookup column value |
| CSV | Single `.csv` file with header row | Match lookup column value |
| JSON Repository | One `.json` file per record, named `{lookupValue}.json` | File name lookup |

## Configuration

Application settings in `backend/src/main/resources/application.yml`:

```yaml
server:
  port: 8080

apimockhub:
  workspace:
    path: ${user.home}/api-mock-hub-workspace
```

## Known Limitations (V1)

- **OpenAPI 3.x only** — Swagger 2.0 specs are rejected with a clear error
- **Single lookup field** — only one field per project for response matching
- **No authentication** — application runs without login
- **No persistent mock state** — running projects must be re-started after application restart
- **Flat JSON for Excel/CSV** — tabular data produces flat JSON objects. Use JSON Repository for nested/complex responses
- **No response delay or custom status codes** — all successful matches return HTTP 200 with JSON
- **No PATCH support** — GET, POST, PUT, DELETE only
- **Local deployment only** — no Docker or cloud support in V1
- **File-based storage** — no database; all data stored in the workspace folder

## Browser Support

- Google Chrome (Latest)
- Microsoft Edge (Latest)

## License

Internal use only.
