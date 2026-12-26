# API Mock Hub - REST API Specification

# Goal

Provide a simple, clean and scalable REST API for the React UI.

These APIs are used only to manage Mock Projects.

The actual Mock APIs are automatically generated from the uploaded OpenAPI specification.

Keep the API surface small and easy to maintain.

---

# Base URL

```
http://localhost:8080/api
```

All management APIs return JSON.

---

# API Groups

1. Project Management
2. Response Data
3. Deployment
4. Test Data
5. Settings

---

# 1. Project Management

## Import OpenAPI

**POST**

```
/api/projects/import
```

Purpose

* Upload OpenAPI file
* Parse specification
* Auto detect

  * Project Name
  * OpenAPI Version
  * Available Endpoints
  * Suggested Lookup Fields
  * Suggested Response Source

Returns

* Project Preview

---

## Create Project

**POST**

```
/api/projects
```

Purpose

Create a new Mock Project.

Input

* Project Name
* Selected Endpoints
* Response Source
* Lookup Field

---

## Get All Projects

**GET**

```
/api/projects
```

Purpose

Return all Mock Projects.

---

## Get Project

**GET**

```
/api/projects/{projectId}
```

Purpose

Return complete project information.

Includes

* Status
* Running URL
* Response Source
* Lookup Field
* Selected Endpoints

---

## Update Project

**PUT**

```
/api/projects/{projectId}
```

Purpose

Update project configuration.

---

## Delete Project

**DELETE**

```
/api/projects/{projectId}
```

Purpose

Delete a project.

---

## Duplicate Project

**POST**

```
/api/projects/{projectId}/duplicate
```

Purpose

Create a copy of an existing project.

---

# 2. Response Data

## Upload Response Data

**POST**

```
/api/projects/{projectId}/response-data
```

Purpose

Upload response data.

Supported formats

* Excel (.xlsx)
* CSV
* JSON Repository

Supports

* Single file
* Multiple files

---

## Reload Response Data

**POST**

```
/api/projects/{projectId}/reload
```

Purpose

Reload updated response files without recreating the project.

---

# 3. Deployment

## Deploy Project

**POST**

```
/api/projects/{projectId}/deploy
```

Purpose

Deploy all Mock APIs.

Returns

* Running URL
* Deployment Status

---

## Start Project

**POST**

```
/api/projects/{projectId}/start
```

Purpose

Start a previously stopped project.

---

## Stop Project

**POST**

```
/api/projects/{projectId}/stop
```

Purpose

Stop a running project.

---

## Test Mock API

**POST**

```
/api/projects/{projectId}/test
```

Purpose

Verify that deployed Mock APIs are reachable.

Returns

* Success
* HTTP Status
* Response Time

---

# 4. Test Data

## Generate Test Data

**POST**

```
/api/test-data/generate
```

Purpose

Generate sample response data.

Supported outputs

* Excel
* CSV
* JSON Repository

The generated file is returned directly as a download.

---

# 5. Settings

## Get Settings

**GET**

```
/api/settings
```

Purpose

Return application settings.

---

## Save Settings

**PUT**

```
/api/settings
```

Purpose

Update

* Workspace Folder
* Default Server Port
* Logging Level

---

# Standard Success Response

```json
{
  "success": true,
  "message": "Operation completed successfully.",
  "data": {}
}
```

---

# Standard Error Response

```json
{
  "success": false,
  "message": "Description of the error."
}
```

---

# HTTP Status Codes

Use only

* 200 OK
* 201 Created
* 400 Bad Request
* 404 Not Found
* 500 Internal Server Error

---

# Generated Mock API URLs

Mock APIs are automatically created after deployment.

Example

```
GET

http://localhost:8080/mock/customer-api/customers/{customerId}
```

These APIs are generated from the uploaded OpenAPI specification.

The application must support:

* Simple JSON
* Nested JSON
* Arrays
* Nested Arrays
* Complex enterprise JSON

The Mock API should always return the stored response exactly as it exists without modifying the JSON structure.

---

# API Design Rules

* REST naming conventions
* JSON only
* Consistent responses
* User-friendly error messages
* No filesystem exposure
* No Java exception details
* Keep APIs simple
* Keep APIs scalable

---

# Out of Scope (Version 1)

Do NOT implement

* Authentication
* Authorization
* API Versioning
* SOAP
* GraphQL
* Database APIs
* Pagination
* Filtering
* Batch APIs
* Async APIs
* WebSockets

---

# Success Criteria

* Every UI action should have one corresponding REST API.
* React UI must never access files directly.
* APIs should remain stable even if the internal implementation changes.
* The design should support future enhancements without breaking existing APIs.
* Complex nested JSON responses must be handled without additional API changes.
