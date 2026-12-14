# AI-Powered Workforce & Onboarding Tracker

A full-stack PMO resource management and onboarding pipeline application that tracks candidate deployment stages and uses **Google Gemini AI** to generate real-time executive status summaries.

## Tech Stack
- **Backend:** Java 17+, Spring Boot 3, Spring Data JPA, Spring RestClient, Lombok
- **Frontend:** Angular, TypeScript, HTML5, CSS3
- **Database:** PostgreSQL
- **AI Integration:** Google Gemini API (`gemini-3.5-flash-lite`)

## Key Features
- **Live Pipeline Tracking:** Add, update, and monitor resources across onboarding stages (`INTERVIEW`, `OFFER_SENT`, `BGV_PENDING`, `DEPLOYED`).
- **Real-Time KPI Metrics:** Instant breakdown of total pipeline, deployed resources, and background verification bottlenecks.
- **AI Executive Summaries:** One-click Gemini AI integration that analyzes live database records and produces actionable 4-bullet PMO leadership reports.

## How to Run Locally
1. **Database:** Create a PostgreSQL database named `workforce_db`.
2. **Backend:** Set `DB_PASSWORD` and `GEMINI_API_KEY` environment variables (or update `application.properties`) and run `BackendApplication.java` on port `8080`.
3. **Frontend:** Navigate to `frontend/`, run `npm install`, then `ng serve` and open `http://localhost:4200`.
