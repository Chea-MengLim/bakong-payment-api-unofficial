# Bakong KHQR Helper API (Unofficial)

> **Important:** This is **not an official Bakong / NBC API**.  
> It is a helper HTTP service that exposes Bakong KHQR functionality via simple REST endpoints.  
> The exposed HTTP endpoints in this project perform **no strict field validation**; callers are responsible for sending valid data.

## Overview

This project is a small Spring Boot service that wraps common Bakong KHQR operations behind simple REST endpoints, so that other applications (web, mobile, or backend) can integrate quickly **without** dealing directly with the Java SDK.

Main features:
- **Check Bakong account** by Bakong ID.
- **Renew Bakong API token** and store it locally.
- **Generate KHQR** for:
  - Individual accounts.
  - Merchant accounts.
- **Verify & decode** existing KHQR strings.
- **Check transaction status** by MD5 hash.

Use this service as a simple integration point for Bakong KHQR features; if you plan to use it beyond internal or test environments, you must harden it (security, validation, monitoring, etc.).

## Tech Stack

- **Language**: Java 21
- **Framework**: Spring Boot 3 (Web, Security, Actuator)
- **Build tool**: Gradle
- **Docs**: springdoc-openapi (Swagger UI)
- **Bakong SDK**: `kh.gov.nbc.bakong_khqr:sdk-java:1.0.0.16`
- **Containerization**: Docker, Docker Compose

## Getting Started

### Prerequisites

- Java 21 (JDK)
- Gradle (optional, wrapper is included: `./gradlew`)
- Docker & Docker Compose (if you want to run it in containers)

### 1. Clone / Copy Project

Place the project in your desired folder (already done in `bakong-api`).

### 2. Configure Environment

Configuration is mainly done via:
- `src/main/resources/application.yml`
- Optional `.env.local` / `.env` files (imported via Spring config)

Relevant properties:

- **Server port (non‑Docker)**: default `8080`
- **Bakong base URL**:
  - Property: `bakong.base-url`
  - Default: `https://api-bakong.nbc.gov.kh/v1`
  - Can be overridden by environment variable `BAKONG_BASE_URL`.

The Bakong access token is stored in a JSON file:

- `bakong_api_token.json`
  - There is a copy in `src/main/resources/static/bakong_api_token.json`.
  - At runtime, the application will read/write `bakong_api_token.json` from the working directory (or classpath static file), especially when you call the renew‑token endpoint.

> **Note on validation:** Request DTOs and controllers **do not enforce strict validation** on fields in this helper project. Make sure your client sends properly formatted values (e.g. valid Bakong IDs, phone numbers, amounts, currency codes, etc.).

### 3. Run Locally (Without Docker)

From the project root:

```bash
./gradlew bootRun
```

On Windows PowerShell:

```powershell
.\gradlew.bat bootRun
```

The API will be available on:

- `http://localhost:8080`

If Swagger UI is enabled by default, you can usually access it at something like:

- `http://localhost:8080/swagger-ui/index.html`

(If this URL does not work, check your SpringDoc configuration.)

### 4. Run with Docker

#### Build and run using Docker only

```bash
docker build -t bakong-api .
docker run --rm -p 8082:8080 --name bakong-api \
  -e BAKONG_BASE_URL="https://api-bakong.nbc.gov.kh/v1" \
  -v bakong-token:/app \
  bakong-api
```

The container exposes port **8080** internally, mapped to **8082** on the host in these examples.

#### Run with Docker Compose

Using `compose.yml`:

```bash
docker compose -f compose.yml up -d
```

This will:
- Build the service using the provided `Dockerfile`.
- Run it as container `lunch-bakong-api`.
- Expose the API on `http://localhost:8082`.
- Mount a named volume `bakong-token` at `/app` so that `bakong_api_token.json` is persisted across restarts.

## API Endpoints

Base server URLs:

- **Local (no Docker)**: `http://localhost:8080`
- **Docker / Compose**: `http://localhost:8082`

### 1. Check Bakong Account

- **URL**: `POST /api/v1/check_bakong_account`
- **Controller**: `CheckBakongAccountController`
- **Request body**: `CheckBakongAccountRequest` (JSON)
- **Response body**: `CheckBakongAccountResponse` (JSON)

Usage example (generic JSON, field names depend on your DTO definition):

```http
POST /api/v1/check_bakong_account
Content-Type: application/json

{
  "bakongId": "user@bakong",
  "phoneNumber": "85512345678"
}
```

> **Note:** No strict validation is enforced at this API layer; invalid field values may result in errors from the underlying Bakong SDK or remote API.

### 2. Renew Bakong Token

- **URL**: `POST /api/v1/renew_token`
- **Controller**: `RenewTokenController`
- **Request body**: `RenewTokenRequest` (JSON)
- **Response body**: `RenewTokenResponse` (JSON)
- **Side effect**: Updates `bakong_api_token.json` with the new token.

Example (fields are illustrative):

```http
POST /api/v1/renew_token
Content-Type: application/json

{
  "clientId": "YOUR_CLIENT_ID",
  "secret": "YOUR_SECRET"
}
```

### 3. KHQR – Generate Individual QR

- **URL**: `POST /api/v1/khqr/generate/individual`
- **Controller**: `BakongKHQRController`
- **Request body**: `IndividualInfoRequest` (JSON)
- **Response body**: JSON:

```json
{
  "success": true,
  "qr": "...",   // KHQR string
  "md5": "..."   // MD5 hash of QR
}
```

### 4. KHQR – Generate Merchant QR

- **URL**: `POST /api/v1/khqr/generate/merchant`
- **Request body**: `MerchantInfoRequest` (JSON)
- **Response body**: same structure as individual:

```json
{
  "success": true,
  "qr": "...",
  "md5": "..."
}
```

### 5. KHQR – Verify

- **URL**: `POST /api/v1/khqr/verify`
- **Request body**: `VerifyQrRequest` (JSON)
  - Example body:

```json
{
  "qrCode": "000201010211..."
}
```

- **Response body**:

```json
{
  "success": true,
  "valid": true
}
```

### 6. KHQR – Decode

- **URL**: `POST /api/v1/khqr/decode`
- **Request body**: `VerifyQrRequest` (JSON, same as verify)`
- **Response body**:

```json
{
  "success": true,
  "data": {
    // KHQRDecodeData fields from Bakong SDK
  }
}
```

### 7. KHQR – Check Transaction by MD5

- **URL**: `POST /api/v1/khqr/transactions/check`
- **Request body**: `CheckTransactionRequest` (JSON)
  - Expected to contain at least an `md5` field.
- **Response body**: `CheckTransactionResponse` (JSON)

Example:

```json
{
  "md5": "abcdef1234567890..."
}
```

## Integration Tips

- **Treat this service as an adapter**: your app (front‑end or another backend) should call these endpoints instead of the Bakong SDK directly.
- **Handle errors on the client side**:
  - Because there is **no strict validation** on the HTTP layer, you may receive error responses propagated from Bakong or from the SDK. Always check HTTP status codes and response content.
- **Secure the service** before real use:
  - Current configuration is for **learning/demo**. If you plan to expose it outside a local environment:
    - Add proper authentication and authorization (e.g., API keys, JWT, etc.).
    - Validate all request payloads (size, format, required fields).
    - Configure CORS, HTTPS, rate limiting, logging, etc.

## Disclaimer

- This project is **not affiliated with, endorsed by, or maintained by** Bakong, the National Bank of Cambodia, or any official entity.
- It is provided **as-is** for convenience when integrating with Bakong KHQR functionality.
- All responsibility for how this service is used lies with the user/integrator.

