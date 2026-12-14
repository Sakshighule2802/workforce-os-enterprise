# WorkforceOS — Enterprise HR & Resource Intelligence Platform

A full-stack workforce operations, organization hierarchy, and AI talent allocation platform built with **Java Spring Boot**, **Spring Security (JWT RBAC)**, **Angular**, **TypeScript**, **PostgreSQL**, and **Google Gemini AI**.

## Key Features
- **360-Degree Employee Dossiers:** Tracks experience, career history, compensation benchmarks (CTC), technical skills, certifications, key achievements, and workspace onboarding readiness.
- **Organization Hierarchy Tree:** Visual reporting structure across HR Partners, Managers, Team Leads, Senior, and Junior engineers.
- **Onboarding Pipeline & Review Timeline:** Interactive Kanban board, multi-step employee onboarding wizard, and timestamped HR/Manager review notes.
- **AI Talent Matcher & Executive Briefings:** Generates automated PMO risk briefings and ranks matching talent against client job descriptions.
- **Role-Based Access Control (RBAC) & Governance:** Stateless JWT authentication (`PMO_ADMIN`, `HIRING_MANAGER`, `VIEWER`), immutable audit trail, and CSV export.

## Architecture & Tech Stack
- **Backend (`backend/`):** Java 17, Spring Boot 3, Spring Security, JWT, Spring Data JPA, PostgreSQL, Docker
- **Frontend (`frontend/`):** Angular, TypeScript, CSS3 Design System (Deployed on Vercel)
