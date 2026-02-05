# Roomly

Roomly is a demo full-stack application for browsing rooms and managing reservations.
The project serves as a **code showcase**, demonstrating backend, frontend, and Docker-based infrastructure working together.

---

## Overview

The application consists of:
- a **Spring Boot REST API** backend,
- a **React + TypeScript** frontend,
- a **PostgreSQL** database,
  all orchestrated via Docker Compose.

The goal of the project is to demonstrate:
- clean backend architecture,
- modern React frontend patterns,
- containerized local development setup.

---

## Tech Stack

### Backend
- Java
- Spring Boot
- Spring Data JPA / Hibernate
- Flyway database migrations
- PostgreSQL

### Frontend
- React
- TypeScript
- Vite
- Redux Toolkit / RTK Query
- i18n (EN / CS)

---

## Prerequisites

To run the application locally, you need:

- **Docker**
- **Docker Compose**

---

## Running the Application

### 1. Clone the repository
 - git clone https://github.com/dusat/roomly.git
 - cd roomly

### 2. Start the application using Docker Compose
 - docker-compose up --build

### 3. Access the application
 - http://localhost:5173/

