# API Mock Hub - Coding Guidelines

# Goal

Write clean, simple and maintainable code.

The project should be easy for any Java developer with basic Spring Boot knowledge to understand and modify.

Prefer readability over clever code.

---

# General Principles

- Keep the solution simple.
- Follow SOLID principles where practical.
- One class should have one responsibility.
- Prefer composition over inheritance.
- Avoid unnecessary abstractions.
- Write code that is easy to debug.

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

Keep the package structure flat.

Do not create deep package hierarchies.

---

# Module Responsibilities

**controller/**

- Receive REST requests
- Validate input
- Call services
- Return responses

**service/**

- Orchestrate application workflows
- Coordinate parser, providers and mock engine

**mock/**

- Runtime request processing
- Response lookup
- Response generation

**provider/**

- Read response data from different storage formats

**parser/**

- Parse and validate OpenAPI specifications

---

# DTO vs Model

DTOs are used only for REST API request and response objects.

Models represent the application's internal business objects.

Do not expose internal Models directly through REST APIs.

---

# Class Design

- One public class per file.
- Keep classes focused.
- Avoid God classes.
- Keep constructors simple.
- Use constructor injection.

---

# Method Design

- Keep methods small.
- One method should perform one task.
- Prefer descriptive method names.
- Avoid deeply nested if-else blocks.
- Return early where possible.

Example

Good

```java
if (project == null) {
    return;
}
```

Avoid

```java
if (project != null) {
    ...
}
```

---

# Naming Conventions

Use meaningful names.

Examples

Good

- ProjectService
- MockEngine
- ExcelProvider
- CsvProvider
- JsonProvider
- OpenApiParser

Avoid

- Service1
- Util
- Helper
- CommonUtils
- Manager

---

# Validation

Use Spring `@Valid` for request validation in REST controllers.

Business rule validation belongs in the Service layer.

---

# REST Controllers

Controllers should

- Validate requests
- Call services
- Return responses

Do NOT place business logic inside controllers.

---

# Storage Providers

Every storage provider must implement the same interface.

Examples

- ExcelProvider
- CsvProvider
- JsonProvider

The Mock Engine must never know which provider is being used.

---

# Error Handling

Use a global exception handler.

Return user-friendly error messages.

Do not expose Java stack traces.

Example

```json
{
  "success": false,
  "message": "Project not found."
}
```

---

# Logging

Use INFO level for

- Project creation
- Deployment
- Project start
- Project stop

Use ERROR level only for failures.

Do not log sensitive information.

---

# Configuration

Store configuration in

application.yml

Avoid hardcoded values.

---

# JSON Processing

Support

- Simple JSON
- Nested JSON
- Arrays
- Nested Arrays
- Large JSON payloads

Never modify the original JSON structure.

Return the stored JSON exactly as it exists.

---

# File Handling

Support

- Excel
- CSV
- JSON

Always validate uploaded files.

Always close file streams properly.

---

# Utility Classes

Utility classes are acceptable only for common reusable functions such as

- File handling
- JSON traversal
- Common formatting

Do not place business logic inside utility classes.

---

# Code Style

- Keep code readable.
- Avoid duplicated logic.
- Extract reusable methods when appropriate.
- Keep methods focused.
- Keep classes small.

---

# Dependencies

Use only approved libraries.

- Spring Boot
- React
- Jackson
- Apache POI
- OpenAPI Parser

Avoid adding new libraries unless absolutely necessary.

---

# Testing

Write unit tests for

- OpenAPI Parser
- Storage Providers
- Mock Engine

Focus on business logic.

---

# Performance

Do not optimize prematurely.

Build for correctness first.

Optimize only when a real performance issue is identified.

---

# Documentation

Public Service and Provider classes should include a short JavaDoc describing their purpose.

Models and DTOs do not require JavaDoc if their names are self-explanatory.

Do not comment obvious code.

---

# What NOT to Build

Do NOT introduce

- Complex Design Patterns
- Reflection
- Dynamic Class Loading
- Custom Frameworks
- Complex Generic Programming
- Multi-threading
- Caching
- Microservices

Keep the application straightforward.

---

# AI Coding Rules

When generating code

- Prefer readability over brevity.
- Reuse existing classes before creating new ones.
- Do not duplicate logic.
- Keep implementations modular.
- Follow all project documents.
- Ask for clarification if a requirement is unclear.
- Do not invent features that are not defined in the requirements.

---

# Success Criteria

- A new developer should understand any class within a few minutes.
- The codebase should remain easy to maintain.
- Prefer the simplest working solution.
- If a solution becomes overly complex, redesign it before implementation.