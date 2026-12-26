# API Mock Hub - Product Roadmap

# Purpose

This document defines the long-term evolution of API Mock Hub.

It is **not** part of the MVP implementation.

The objective is to enhance the product through small, incremental improvements without redesigning the architecture.

Every future feature should extend the existing solution rather than replace it.

---

# Version 1.0 (MVP)

## Goal

Allow QA Engineers to create and deploy Mock REST APIs within 5 minutes.

## Features

* Upload OpenAPI Specification
* Auto Discover Endpoints
* Create Mock Project
* Excel Response Source
* CSV Response Source
* JSON Repository
* Single Lookup Field
* Deploy Mock APIs
* Start / Stop Mock APIs
* Project Management
* Test Data Generator
* Support Nested JSON
* Support Complex Enterprise JSON

Version 1.0 should remain lightweight, beginner-friendly and easy to maintain.

---

# Version 1.1

## Goal

Improve usability without changing the architecture.

## Features

* Search Projects
* Sort Projects
* Import Existing Mock Projects
* Export Mock Projects
* Better Validation Messages
* Better Error Messages
* Auto Save Project Configuration
* Default Response (when lookup data is not found)
* Dark Mode

No architectural changes.

---

# Version 1.2

## Goal

Enhance API virtualization capabilities.

## Features

* Multiple Lookup Fields
* Header Based Lookup
* Response Delay Simulation
* HTTP Status Code Simulation
* Custom Response Headers
* Request Validation against OpenAPI Specification

These features extend the Mock Engine without changing the architecture.

---

# Version 2.0

## Goal

Introduce AI-assisted productivity.

## Features

* AI Suggest Lookup Field
* AI Generate Sample Test Data
* AI Generate Mock Responses
* AI Detect Missing Response Data

AI should assist QA Engineers.

AI should never replace manual control.

---

# Version 2.1

## Goal

Improve response data management.

## Features

* Database Storage Provider
* XML Storage Provider
* REST API Storage Provider
* Bulk Response Import

Each new storage type should be implemented as a new Storage Provider.

The Mock Engine should remain unchanged.

---

# Version 2.2

## Goal

Support advanced API virtualization.

## Features

* Stateful Mock APIs
* Request History
* Request Audit Log
* Conditional Responses
* Response Rules
* Environment Variable Support

Environment Variables should support simple placeholders only.

Examples

```text
${BASE_URL}

${HOST}

${PORT}

${CURRENT_DATE}
```

No scripting or expression language.

---

# Version 3.0

## Goal

Enterprise readiness.

## Features

* User Authentication
* Role-Based Access
* Team Workspaces
* Project Sharing
* Git Integration
* Response Version History
* Docker Support

These features should integrate with the existing architecture without changing the core workflow.

---

# Future Considerations

Evaluate only if customers request them.

Possible enhancements

* SOAP Support
* GraphQL Support
* Cloud Deployment
* Kubernetes Deployment
* Performance Test Data Generation
* API Performance Simulation
* Request Recording
* Traffic Replay

Do not implement these until there is a clear business need.

---

# Product Principles

Every future enhancement should follow these principles.

* Keep the user experience simple.
* Preserve backward compatibility.
* Avoid unnecessary configuration.
* Extend existing modules rather than creating new ones.
* Keep the product easy for QA Engineers.
* Prioritize business value over feature count.

---

# Features Requiring Strong Business Justification

The following features should only be implemented if requested by customers.

* Database Storage
* Authentication
* Team Collaboration
* Docker
* Cloud Deployment
* Kubernetes
* SOAP
* GraphQL
* Request Recording
* Traffic Replay

Do not add these by default.

---

# Success Criteria

The product should evolve without architectural redesign.

Every new capability should fit naturally into the existing architecture.

The core promise of the product must always remain the same:

> **Allow QA Engineers to create, deploy and use Mock APIs quickly, easily and reliably.**
