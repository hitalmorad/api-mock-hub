# API Mock Hub

## Product Vision

API Mock Hub is a lightweight web application that enables QA Engineers to create, deploy and manage Mock REST APIs using existing API definitions and configurable response data without writing any code.

The application is designed to remove backend dependencies during API testing while remaining extremely simple to use.

The product should focus on solving one problem exceptionally well rather than trying to become a complete API virtualization platform.

---

# Product Goal

The product must solve one problem exceptionally well.

> **Allow QA Engineers to create, deploy and use Mock APIs in less than 5 minutes.**

Everything else is secondary.

---

# Guiding Principle

Every feature added to this product must answer one simple question.

> **"Will this save time for a QA Engineer?"**

If the answer is **No**, do not include the feature in Version 1.

---

# Target Users

### Primary User

QA Engineer

### Secondary User

QA Lead

Version 1 does not require authentication or user management.

---

# MVP Scope

The MVP contains only the following capabilities.

## 1. Create Mock Project

Allow users to:

* Upload OpenAPI / Swagger
* Automatically discover available APIs
* Select one or more endpoints
* Create a Mock Project

Users should never manually create API definitions.

---

## 2. Response Sources

Each Mock Project should support one configurable response source.

Supported response sources:

* Excel (.xlsx)
* CSV
* JSON Repository

The architecture should allow future storage providers without changing existing business logic.

---

## 3. Lookup Mapping

Allow the user to select one lookup field.

Examples:

* customerId
* employeeId
* accountNumber
* orderId

The lookup field is extracted from the incoming request and used to locate matching response data.

Version 1 supports only one lookup field.

---

## 4. Automatic Response Generation

For Excel and CSV response sources:

* The application should automatically generate JSON responses using the uploaded OpenAPI response schema.
* QA Engineers should only maintain response data.
* QA Engineers should never manually build JSON responses.

For complex APIs:

* Users can select JSON Repository.
* The matching JSON file should be returned directly.

---

## 5. Deploy Mock APIs

Deploy Mock APIs with a single click.

Display:

* Running URL
* Port
* Status

Deployment should require no additional configuration.

---

## 6. Test Data Generator

Generate sample response data.

Supported output formats:

* Excel
* CSV
* JSON Repository

The generated data should contain realistic sample values suitable for API testing.

---

## 7. My Projects

Users should be able to:

* Create
* Open
* Start
* Stop
* Edit
* Duplicate
* Delete

their Mock Projects.

Every Mock Project should remain independent and portable.

---

# JSON Support

The application must support:

* Simple JSON
* Nested JSON
* JSON Arrays
* Nested Arrays
* Complex Enterprise JSON

Simple APIs should use Excel or CSV.

Complex APIs should use JSON Repository.

---

# Success Criteria

A new QA Engineer should be able to:

Start the application

↓

Upload Swagger/OpenAPI

↓

Select Response Source

↓

Deploy Mock API

↓

Call the Mock API successfully

↓

Within **5 minutes**

without reading documentation or asking for developer assistance.

---

# Definition of Success

This product is successful if a Manual QA Engineer can:

* Create a Mock Project
* Deploy Mock APIs
* Modify response data
* Test applications

without writing code or asking a developer for help.

---

# Out of Scope (Version 1)

The following features are intentionally excluded from the MVP.

* Authentication
* User Management
* Role Management
* Database Storage
* SOAP
* GraphQL
* AI Chat
* Analytics
* Reports
* Dashboards
* Performance Testing
* Versioning
* Git Integration
* Cloud Deployment
* Request Recording
* Traffic Replay
* Conditional Responses
* Response Delay
* Error Simulation

These may be considered after the MVP has been successfully adopted by the QA team.

---

# Product Philosophy

Keep everything simple.

Hide technical complexity from users.

Users should think only in terms of:

**API**

↓

**Response Data**

↓

**Deploy**

↓

**Test**

The application should automatically handle response generation, routing and runtime behavior behind the scenes.

The application should feel like a lightweight productivity tool rather than an enterprise platform.

---

# Design Principles

* Simplicity over flexibility.
* Convention over configuration.
* No coding required for QA Engineers.
* Modular architecture.
* Clean and readable code.
* Portable file-based projects.
* Easy to maintain.
* Easy to extend.
* Technology agnostic.

---

# MVP Mission

Build one feature exceptionally well.

> **Upload → Configure → Deploy → Test**

Everything else can evolve after Version 1 based on real user feedback.
