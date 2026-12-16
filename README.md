# Subscription Manager

A full-stack web application for tracking and managing recurring subscriptions with real-time CRUD functionality.

## Screenshots

<img width="1175" height="736" alt="image" src="https://github.com/user-attachments/assets/6ec803b3-6a6b-4ed2-a5fe-8c5b6037d08a" />

## Features
- Add, view, edit, and delete recurring subscriptions
- Layered backend architecture (`Main`, `SubscriptionService`, `SubscriptionDAO`)
- RESTful JSON API connecting React frontend with Javalin backend
- Database configuration via environment variables (`.env.example` included)

## Tech Stack
- **Backend:** Java 21, Javalin, JDBC, Maven
- **Database:** MySQL
- **Frontend:** React, Vite, JavaScript, CSS

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/subscriptions` | Fetch all subscriptions |
| `POST` | `/subscriptions` | Add a new subscription |
| `PUT` | `/subscriptions/{id}` | Update an existing subscription |
| `DELETE` | `/subscriptions/{id}` | Remove a subscription |

## Getting Started

### Prerequisites
- Java 21 & Maven
- Node.js (v18+) & npm
- MySQL Server

### 1. Clone the repository
```bash
git clone [https://github.com/Konieczny-Konrad/subscription-manager.git](https://github.com/Konieczny-Konrad/subscription-manager.git)
cd subscription-manager
```

### 2. Set up the database
```sql
CREATE DATABASE IF NOT EXISTS subscriptions_db;
USE subscriptions_db;

CREATE TABLE subscriptions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    billing_cycle VARCHAR(50),
    next_payment_date DATE
);
```

### 3. Configure environment variables
Set the following environment variables based on `.env.example`:
- `DB_URL` (e.g., `jdbc:mysql://localhost:3306/subscriptions_db`)
- `DB_USER`
- `DB_PASSWORD`

### 4. Run the Backend
Run `Main.java` from IntelliJ IDEA or via Maven:
```bash
mvn clean compile exec:java
```

### 5. Run the Frontend
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

## Author
Created by **Konrad Konieczny** ([@Konieczny-Konrad](https://github.com/Konieczny-Konrad)).
