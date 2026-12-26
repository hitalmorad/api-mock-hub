# API Mock Hub - Kiro Build Plan

# Goal

Build the application in small, reviewable phases.

Complete one phase at a time.

Wait for approval before starting the next phase.

Do not build the entire application in one iteration.

---

# General Rules

- Read all documents in the `/docs` folder before starting.
- Follow the Product, Architecture, API and Coding Guidelines.
- Keep the implementation simple.
- Do not invent new features.
- Complete one phase at a time.
- Wait for approval before moving to the next phase.

---

# Phase 0 - Technology Setup

## Objective

Freeze the technology stack.

## Tasks

- Create Backend project
- Create Frontend project
- Verify selected technologies
- Configure project structure
- Verify application starts

## Deliverable

Technology stack finalized.

Project starts successfully.

STOP.

Wait for approval.

---

# Phase 1 - Project Setup

## Objective

Create the application foundation.

## Tasks

- Configure workspace folder
- Configure default server port
- Create application settings
- Configure Maven
- Configure Vite
- Create package structure
- Verify backend starts
- Verify frontend starts

## Deliverable

Backend and Frontend running successfully.

Workspace initialized.

STOP.

Wait for approval.

---

# Phase 2 - OpenAPI Import

## Objective

Allow users to import an OpenAPI specification.

## Tasks

- Upload OpenAPI file
- Parse specification
- Detect Project Name
- Detect OpenAPI Version
- Detect available endpoints
- Detect lookup fields
- Suggest response source
- Display Project Preview

## Deliverable

Project Preview screen working.

STOP.

Wait for approval.

---

# Phase 3 - Project Management

## Objective

Create and manage Mock Projects.

## Tasks

- Create Project
- Edit Project
- Delete Project
- Duplicate Project
- List Projects
- Create Workspace folder
- Save OpenAPI file
- Save mock-config.json
- Create responses folder

## Deliverable

Projects created successfully.

Workspace structure created automatically.

STOP.

Wait for approval.

---

# Phase 4 - Response Data

## Objective

Manage response data.

## Tasks

- Upload Excel
- Upload CSV
- Upload JSON Repository
- Validate uploaded files
- Reload response data

## Deliverable

Response files uploaded and validated successfully.

STOP.

Wait for approval.

---

# Phase 5A - Basic Mock Engine

## Objective

Deploy and run Mock APIs.

## Tasks

- Deploy Project
- Start Project
- Stop Project
- Register Mock APIs
- Extract Lookup Field
- Read response data
- Return simple JSON response

## Deliverable

Mock APIs working successfully for simple JSON.

STOP.

Wait for approval.

---

# Phase 5B - Advanced JSON Support

## Objective

Support enterprise JSON structures.

## Tasks

- Nested JSON
- Arrays
- Nested Arrays
- Complex JSON
- Large payloads
- Lookup failure handling
- Friendly error responses

## Deliverable

Complex enterprise JSON supported successfully.

STOP.

Wait for approval.

---

# Phase 6 - Test Data Generator

## Objective

Generate sample response data.

## Tasks

- Generate Excel
- Generate CSV
- Generate JSON Repository
- Download generated files

## Deliverable

Sample test data generated successfully.

STOP.

Wait for approval.

---

# Phase 7 - UI Polish

## Objective

Improve user experience.

## Tasks

- Loading indicators
- Success messages
- Error messages
- Better validation
- Minor UI improvements
- Improve responsiveness

## Deliverable

Application ready for QA team usage.

STOP.

Wait for approval.

---

# Phase 8 - Testing

## Objective

Validate the MVP.

## Tasks

- Unit Testing
- Integration Testing
- Manual Testing
- Bug Fixing
- Final Review

## Deliverable

Version 1 ready for release.

STOP.

---

# Build Rules

- Never skip a phase.
- Never combine multiple phases.
- Never build future features.
- Keep every phase independently testable.
- Ensure the application compiles after every phase.
- Existing functionality must continue working.
- Follow the Coding Guidelines throughout implementation.

---

# Out of Scope (Version 1)

Do NOT build

- Authentication
- Authorization
- Database
- AI Features
- SOAP
- GraphQL
- Analytics
- Reports
- Dashboards
- Plugins
- Cloud Deployment
- Microservices
- Request Recording
- Traffic Replay

These belong to future versions.

---

# Success Criteria

At the end of every phase

- The application compiles successfully.
- Existing functionality continues working.
- Code follows the Coding Guidelines.
- The solution remains simple and maintainable.
- Wait for approval before starting the next phase.