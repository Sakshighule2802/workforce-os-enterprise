# WorkforceOS — Hiring-to-Deployment & Academy Operations Management System

An enterprise internal operations platform built to manage candidates and trainees across the end-to-end **Recruitment, Academy Training, Technical Assessment, Readiness Verification, and Client Deployment** lifecycle.

Engineered with **Java 17**, **Spring Boot 3**, **Spring Security (JWT RBAC)**, **Spring Data JPA**, **PostgreSQL**, **Angular**, **TypeScript**, and **Google Gemini AI**.

---

## System Previews

### 1. Role-Based Authentication & Access Control
![Authentication Screen](<frontend/public/Screenshot 2026-12-15 010347.png>)

### 2. Operational MIS Dashboard & Bottleneck Queues
![Operational MIS Dashboard](<frontend/public/Screenshot 2026-12-15 005200.png>)
![Actionable Bottleneck Queues](<frontend/public/Screenshot 2026-12-15 005209.png>)

### 3. Recruitment & Candidate Lifecycle Management
![Recruitment Management](<frontend/public/Screenshot 2026-12-15 004650.png>)

### 4. Academy Training & Batch Operations
![Academy Training Operations](<frontend/public/Screenshot 2026-12-15 004959.png>)
![Trainee Progress & Roster](<frontend/public/Screenshot 2026-12-15 005006.png>)

### 5. Technical Assessments & Gate Evaluation
![Assessment Gates](<frontend/public/Screenshot 2026-12-15 005116.png>)

### 6. Deployment Readiness & Client Allocation
![Readiness Gate Verification](<frontend/public/Screenshot 2026-12-15 005142.png>)
![Client Project Allocation](<frontend/public/Screenshot 2026-12-15 005252.png>)
![Deployment Pipeline Status](<frontend/public/Screenshot 2026-12-15 005302.png>)

### 7. AI Resource Allocation Matcher
![AI Talent Matcher](<frontend/public/Screenshot 2026-12-15 010308.png>)

### 8. Immutable System Audit & Governance Log
![Audit Log](<frontend/public/Screenshot 2026-12-15 010318.png>)

---

## Core Business Lifecycle & State-Machine Validation

WorkforceOS enforces strict operational lifecycle transitions in the Java service layer rather than permitting arbitrary status updates:

`REGISTERED` → `SCREENING` → `HIRING_CONFIRMED` → `TRAINING_IN_PROGRESS` → `ASSESSMENT` → `PASSED / RETAKE_REQUIRED / FAILED` → `DEPLOYMENT_READINESS_REVIEW` → `DEPLOYMENT_PENDING` → `DEPLOYED`

* **Exception States:** `ON_HOLD`, `WITHDRAWN`, `REJECTED`, `TRAINING_DROPPED`, and `DEPLOYMENT_DELAYED` require mandatory documented operational reasons and are logged in the audit trail.
* **Lifecycle Gate Rules:**
  * Candidates must be `SELECTED` or `OFFER_ACCEPTED` before training batch enrollment, and duplicate active enrollments are blocked.
  * Training completion requires `100%` curriculum progress and at least `75%` attendance.
  * Assessments can only be scheduled after training completion, automatically evaluate pass criteria, and enforce a maximum of 2 retake attempts.
  * Final deployment requires all 5 readiness criteria (*Hiring Confirmed, Training Completed, Assessment Passed, Documentation Verified, Operational Approval*) plus an allocated client project.

---

## Enterprise Modules

1. **Operational MIS Dashboard:** Real-time database KPIs (*Total Registered, Selected, In Training, Training Completed, Assessment Pending/Passed/Failed, Deployment Ready, Awaiting Deployment, Total Deployed, On Hold*), batch progress bars, actionable bottleneck queues, and Gemini AI executive briefings.
2. **Hiring & Recruitment:** Candidate registration (`WOS-YYYY-XXXX` auto-generated codes), role/technology categorization, batch filtering, and lifecycle decision tracking.
3. **Academy Training:** Cohort batch creation, trainee enrollment, and attendance/completion progress management.
4. **Technical Assessments:** Exam scheduling, score recording, pass/fail calculation, and retake eligibility tracking.
5. **Deployment Readiness & Allocation:** Two-stage readiness verification checklist and client project/business unit deployment.
6. **AI Allocation Matcher:** Integrates Google Gemini AI to rank undeployed candidates against client project requirements based on skills and readiness status.
7. **RBAC & Immutable Audit Trail:** Method-level Spring Security (`@PreAuthorize`) across 7 roles (`ADMIN`, `HR_RECRUITMENT`, `TRAINING_COORDINATOR`, `ASSESSMENT_COORDINATOR`, `OPERATIONS`, `DEPLOYMENT_MANAGER`, `VIEWER`) with timestamped audit logs and categorized notes.

---

## Project Structure

* `backend/` — Java Spring Boot REST API (`controller`, `service`, `repository`, `model`, `security`, `exception`, `Dockerfile`)
* `frontend/` — Angular & TypeScript single-page application (`src/app`, `src/styles.css`, `public`)

---

## Local Setup & Execution

1. **Database:** Create a PostgreSQL database named `workforce_db`.
2. **Backend:** Configure `DB_PASSWORD` and `GEMINI_API_KEY` in `backend/src/main/resources/application.properties` (or via environment variables) and run `mvn spring-boot:run` inside `backend/`.
3. **Frontend:** Run `npm install` and `ng serve --open` inside `frontend/`, then open `http://localhost:4200`.

### Default Role Sandbox Accounts

* **Admin Operations:** `admin@workforce.ai` / `admin123`
* **HR & Recruitment:** `hr@workforce.ai` / `hr123`
* **Training Coordinator:** `training@workforce.ai` / `train123`
* **Read-Only Stakeholder:** `viewer@workforce.ai` / `viewer123`
