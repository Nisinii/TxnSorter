# TxnSorter: Transaction Classification and Review API

![CI](https://github.com/Nisinii/TxnSorter/actions/workflows/ci.yml/badge.svg)

A backend service that sorts bank transactions into categories and lets a person review the result. Each review is saved, so the service can show how often the classifier was right.

## Features

- Register and log in with HTTP Basic auth (passwords stored with BCrypt)
- Create, read, update and delete transactions
- Rule-based classifier that gives a category and a confidence score
- Review endpoint where a person accepts or corrects the category
- Stats endpoint with agreement rate and the most corrected categories
- Paged lists
- Swagger UI for trying the API in the browser

## Tech

Java 21, Spring Boot, Spring Security, Spring Data JPA, MySQL, Maven, Docker, GitHub Actions

## Run it

### With Docker

```powershell
docker compose up --build
```

### Without Docker

Start a local MySQL database that matches `src/main/resources/application.yml`, then run:

```powershell
.\mvnw spring-boot:run
```

The app runs at http://localhost:8080. Open http://localhost:8080/swagger-ui.html to try it.

1. Call `POST /api/auth/register` to create a user.
2. Click **Authorize** and enter the same username and password.
3. Try the other endpoints.

## Main endpoints

| Method | Path | What it does |
|--------|------|--------------|
| POST | /api/auth/register | Create a user (public) |
| GET | /api/items | List items, with paging |
| POST | /api/items | Create an item and classify it |
| POST | /api/items/{id}/review | Accept or correct the category |
| GET | /api/stats | Agreement rate and most corrected categories |

All endpoints except register and the Swagger pages need a login.

## Example

Create an item:

```bash
curl -X POST http://localhost:8080/api/items \
  -u myuser:mypassword \
  -H "Content-Type: application/json" \
  -d '{"text": "NETFLIX 9.99"}'
```

Response (201 Created):

```json
{
  "id": 3,
  "text": "NETFLIX 9.99",
  "suggestedLabel": "SUBSCRIPTIONS",
  "confidence": 0.9,
  "createdAt": "2026-12-02T18:39:26.841887700Z"
}
```

After some items are reviewed, `GET /api/stats` returns a summary like this:

```json
{
  "totalReviewed": 4,
  "agreed": 2,
  "corrected": 2,
  "agreementRate": 0.5,
  "mostCorrected": [ ... ]
}
```

## How the classifier works

The classifier sits behind an interface, so it is easy to replace. The current version uses keyword rules. For example, UBER gives TRANSPORT, ICA MAXI gives GROCERIES, and NETFLIX gives SUBSCRIPTIONS. If nothing matches, the category is OTHER. A machine learning model could be added later without changing the controllers.

## Design notes

- Passwords are hashed with BCrypt and never stored in plain text.
- Only the register endpoint and the Swagger pages are public. Everything else needs a login.
- The classifier interface keeps the rules separate from the web layer.
- Reviews are stored, so the stats come from real human feedback.

## Tests

```powershell
.\mvnw clean verify
```

Tests run on every push with GitHub Actions.

## Future Implementation

- Bulk upload of transactions
- Clearer error messages for bad input
- A simple React UI
