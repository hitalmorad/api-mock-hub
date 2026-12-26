# API Mock Hub - Architecture

## Goal

The architecture must be:

* Simple
* Modular
* Easy to understand
* Easy to maintain
* Easy to extend

Do not over-engineer the solution.

The code should be understandable by any Java developer with basic Spring Boot knowledge.

---

# Overall Architecture

```
React UI

      │

REST API (Spring Boot)

      │

Mock Module

      │

Storage Provider

      │

Excel / CSV / JSON Repository
```

Keep the architecture simple.

---

# Modules

Only five modules are required.

## 1. UI

Responsibilities

* Dashboard
* Create Mock API Wizard
* My Projects
* Test Data Generator
* Settings

The UI must never contain business logic.

---

## 2. REST API

Responsibilities

* Receive UI requests
* Validate input
* Call business services
* Return responses

No business logic.

---

## 3. Mock Module

This is the heart of the application.

Responsibilities

* Import OpenAPI
* Parse API definitions
* Create Mock Project
* Read project configuration
* Deploy Mock APIs
* Extract lookup field
* Retrieve response data
* Generate JSON response
* Return HTTP response

Only this module contains business logic.

---

## 4. Storage Provider

Responsibilities

Read response data from different storage types.

Every storage type must implement the same interface.

Supported providers

* Excel
* CSV
* JSON Repository

Future providers

* Database
* REST API
* XML

The Mock Module should never know which provider is being used.

---

## 5. Workspace

Every Mock Project is stored in the local workspace.

Example

Workspace/

```
CustomerServiceAPI/

    openapi.yaml

    mock-config.json

    responses/

    generated/

    logs/
```

Projects should remain completely portable.

No database is required for Version 1.

---

# Mock Runtime

Use one embedded Spring Boot server.

All deployed Mock APIs should run under different URL paths.

Examples

http://localhost:8080/mock/customer

http://localhost:8080/mock/order

Do not create multiple embedded servers.

Do not assign dynamic ports.

Keep deployment simple for QA Engineers.

---

# Storage Provider Interface

Create one interface.

StorageProvider

Functions

* load()
* find()
* save() (optional)
* validate()

Every provider must implement the same interface.

Providers must not contain business logic.

---

# Lookup Result

If no matching response data is found,

Return

HTTP 404

```json
{
  "message": "No mock response found."
}
```

No additional configuration is required.

---

# Mock Runtime Flow

Upload OpenAPI

↓

Automatically Detect

* Project Name
* OpenAPI Version
* Available Endpoints
* Lookup Fields
* Suggested Response Source

↓

User Reviews Configuration

↓

Deploy

↓

Project Running

↓

Incoming Request

↓

Extract Lookup Field

↓

Storage Provider Finds Matching Data

↓

Generate Response

↓

Return HTTP Response

---

# Design Rules

* One class = One responsibility.
* Keep classes small.
* Keep methods readable.
* Prefer composition over inheritance.
* Prefer interfaces.
* Use constructor injection.
* Keep package structure flat.
* Avoid unnecessary utility classes.
* Avoid static helper methods unless absolutely necessary.

---

# Project Structure

```
src/

    controller/

    service/

    mock/

    provider/

    parser/

    model/

    dto/

    config/

    exception/
```

Keep the package structure shallow.

Avoid deep nesting.

---

# Supported OpenAPI Version

Version 1 supports

* OpenAPI 3.x

Swagger/OpenAPI 2.0 is out of scope for the MVP.

---

# External Libraries

* Spring Boot
* React
* Apache POI
* Jackson
* OpenAPI Parser
* Maven

Do not introduce additional libraries unless they provide significant value.

---

# Non Goals

Do NOT build

* Authentication
* User Management
* Database
* Scheduling
* Plugins
* Microservices
* Cloud Deployment
* Messaging
* Caching
* Workflow Engine

Keep everything inside one Spring Boot application.

---

# Success Criteria

A developer joining the project should understand the architecture within one hour.

Adding a new Storage Provider should not require changes to the Mock Module.

Adding new UI screens should not require business logic changes.

The architecture should remain simple, modular and easy to extend.

If a design decision increases complexity without improving usability, it should not be included in Version 1.
