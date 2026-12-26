# API Mock Hub - Technology Stack

# Goal

Use a simple, stable and enterprise-friendly technology stack.

The solution should be:

* Easy to develop
* Easy to understand
* Easy to maintain
* Easy to extend

Prefer proven technologies over introducing additional frameworks.

---

# Architecture Style

Application Type

* Monolithic Application

Communication

* REST APIs

Deployment

* Local Machine (Version 1)

Storage

* Local File System

No Database is required for Version 1.

---

# Backend

Language

* Java 21 (LTS)

Framework

* Spring Boot 3.x

Build Tool

* Maven

REST Framework

* Spring Web

Configuration

* application.yml

Dependency Injection

* Spring Boot Constructor Injection

JSON Processing

* Jackson

Validation

* Jakarta Validation (@Valid)

Logging

* SLF4J
* Logback

---

# Frontend

Framework

* React

Language

* TypeScript

Build Tool

* Vite

UI Framework

* Material UI (MUI)

HTTP Client

* Axios

Routing

* React Router

Icons

* Material Icons

Notifications

* MUI Snackbar

---

# REST API Support

The application exposes two types of REST APIs.

## 1. Management APIs

Used internally by the React UI.

Examples

* Import OpenAPI
* Create Project
* Update Project
* Delete Project
* Deploy Project
* Upload Response Data
* Generate Test Data

Base URL

```
http://localhost:8080/api
```

---

## 2. Generated Mock APIs

Automatically generated from the uploaded OpenAPI specification.

Supported Methods

* GET
* POST
* PUT
* DELETE

Supported Lookup Sources

* Path Parameters
* Query Parameters
* JSON Request Body

The Mock Engine should automatically extract the configured lookup field and return the mapped response.

---

# OpenAPI Support

Parser

* io.swagger.parser.v3:swagger-parser

Supported Versions

* OpenAPI 3.x

OpenAPI 2.0 may be added in a future release.

---

# Response Data

Supported Formats

* Excel (.xlsx)
* CSV
* JSON Repository

Libraries

Excel

* Apache POI

CSV

* Apache Commons CSV

JSON

* Jackson

---

# Project Storage

Storage Type

* Local File System

Workspace Structure

```
workspace/

    CustomerAPI/

        openapi.yaml

        mock-config.json

        responses/

            Customer.xlsx

or

            Customer.csv

or

            1001.json

            1002.json
```

Projects should be portable.

No database.

---

# Development Tools

IDE

* VS Code
* Kiro

Version Control

* Git

Repository

* GitHub

API Client

* Postman (Optional)

---

# Folder Structure

```
api-mock-hub/

    backend/

    frontend/

    workspace/

    docs/
```

Backend and Frontend should remain independent.

---

# Coding Style

Backend

* Small REST Controllers
* Small Services
* Constructor Injection
* Single Responsibility
* Modular Design

Frontend

* Functional Components
* React Hooks
* TypeScript Interfaces
* Reusable UI Components

---

# Approved Libraries

Backend

* Spring Boot
* Jackson
* Apache POI
* Apache Commons CSV
* Swagger Parser

Frontend

* React
* TypeScript
* Material UI
* Axios

Do not introduce additional libraries unless they provide significant value.

---

# Running the Application

Backend

```bash
mvn spring-boot:run
```

Frontend

```bash
npm install

npm run dev
```

---

# Browser Support

Support

* Google Chrome (Latest)
* Microsoft Edge (Latest)

---

# Technology Principles

Choose technologies that are

* Stable
* Free and Open Source
* Enterprise Proven
* Easy to Learn
* Well Documented
* Easy to Debug
* Easy to Maintain

Before introducing any new library or framework, verify that it provides significant value over the standard approach.

---

# Out of Scope (Version 1)

Do NOT use

* Node.js Backend
* Express
* Angular
* Vue
* MongoDB
* MySQL
* PostgreSQL
* Redis
* Kafka
* RabbitMQ
* Docker
* Kubernetes
* Microservices
* GraphQL
* SOAP

These can be evaluated in future versions if required.

---

# Success Criteria

* A new developer can set up the project within 15 minutes.
* The application runs using simple commands.
* The technology stack remains stable for years.
* The codebase is easy to understand and maintain.
* Future enhancements can be added without changing the core architecture.
