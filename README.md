# WorkforceOS — Hiring-to-Deployment & Academy Operations Management System

An internal enterprise operations management platform engineered to track candidates and trainees across the end-to-end **Recruitment, Academy Training, Technical Assessment, Readiness Verification, and Client Deployment** lifecycle.

Built with **Java 17**, **Spring Boot 3**, **Spring Security (JWT RBAC)**, **Spring Data JPA**, **PostgreSQL**, **Angular**, **TypeScript**, and **Google Gemini AI**.

---

## Core Business Workflow & Lifecycle State Machine

WorkforceOS enforces strict operational lifecycle transitions in the backend rather than allowing arbitrary status updates:

`REGISTERED` → `SCREENING` → `HIRING_CONFIRMED` → `TRAINING_IN_PROGRESS` → `ASSESSMENT` → `PASSED / RETAKE_REQUIRED / FAILED` → `DEPLOYMENT_READINESS_REVIEW` → `DEPLOYMENT_PENDING` → `DEPLOYED`

* **Exception States:** `ON_HOLD`, `WITHDRAWN`, `REJECTED`, `TRAINING_DROPPED`, `DEPLOYMENT_DELAYED` (with mandatory documented operational reasons).

---

## Key Enterprise Modules

### 1. Operational MIS Dashboard & Analytics
* Real-time database-driven KPIs: *Total Registered, Selected, In Training, Training Completed, Assessment Pending/Passed/Failed, Deployment Ready, Awaiting Deployment, Total Deployed, and On Hold*.
* Live cohort completion progress bars, lifecycle distribution charts, and actionable bottleneck queues.

### 2. Hiring & Recruitment Management
* Candidate registration with structured role and technology catalogs (`WOS-YYYY-XXXX` auto-generated codes).
* Screening, interview, selection, and offer tracking with batch and stage filtering.

### 3. Academy Training & Batch Operations
* Create technology-aligned training cohorts (`TrainingBatch`) and assign confirmed candidates (`CandidateTraining`).
* Attendance and completion tracking enforcing business rules (*100% completion and ≥75% attendance required before marking training complete*).

### 4. Technical Assessment & Retake Gates
* Assessment scheduling (restricted to candidates who have completed training).
* Automated score evaluation against configurable pass criteria, automatically assigning `PASSED`, `RETAKE_REQUIRED` (up to 2 attempts), or `FAILED`.

### 5. Deployment Readiness & Client Allocation
* 5-point operational readiness verification (*Hiring Confirmed, Training Completed, Assessment Passed, Documentation Verified, Operational Approval*).
* Final project and business unit allocation upon readiness sign-off.

### 6. Role-Based Access Control (RBAC) & Immutable Audit Trail
* Stateless JWT authentication with BCrypt password hashing enforced at the Spring Security method level (`@PreAuthorize`) across 7 enterprise roles:
  * `ADMIN`, `HR_RECRUITMENT`, `TRAINING_COORDINATOR`, `ASSESSMENT_COORDINATOR`, `OPERATIONS`, `DEPLOYMENT_MANAGER`, `VIEWER`
* Immutable `AuditLog` and categorized `CandidateNote` history recording every state transition, actor, timestamp, and reason.

---

## System Architecture

```text
workforce-ai-tracker/
├── backend/                        # Java 17 + Spring Boot 3 REST API
│   ├── src/main/java/com/sakshi/backend/
│   │   ├── controller/             # Auth, Operations & AI Report REST Controllers
│   │   ├── service/                # Lifecycle State-Machine, MIS Analytics & Gemini AI Services
│   │   ├── repository/             # Spring Data JPA Repositories
│   │   ├── model/                  # Relational Entities (Candidate, Batch, Training, Assessment, Deployment, Note, Audit)
│   │   ├── security/               # Stateless JWT Filter & Method-Level RBAC Config
│   │   └── exception/              # Global REST Exception Handler
│   └── Dockerfile                  # Multi-stage Maven + Eclipse Temurin JRE container
└── frontend/                       # Angular + TypeScript Matte Glassmorphic UI
    └── src/app/                    # Modular MIS, Recruitment, Training, Assessment & Deployment Views
```

---

## Local Setup & Execution

### Prerequisites
* Java 17+, Maven 3.9+, Node.js 18+, Angular CLI, PostgreSQL 15+

### 1. Start the Backend
1. Create a PostgreSQL database named `workforce_db`.
2. Set environment variables (`DB_PASSWORD`, `GEMINI_API_KEY`) or update `backend/src/main/resources/application.properties`.
3. Run:
   ```bash
   cd backend
   mvn spring-boot:run
   ```

### 2. Start the Frontend
```bash
cd frontend
npm install
ng serve --open
```
Open `http://localhost:4200` and sign in using the built-in role accounts (`admin@workforce.ai` / `admin123`, `hr@workforce.ai` / `hr123`, `training@workforce.ai` / `train123`, `viewer@workforce.ai` / `viewer123`).
