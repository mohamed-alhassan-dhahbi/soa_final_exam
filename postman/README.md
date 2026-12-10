# Postman collections

One folder per service, each with its own collection, plus one shared environment.

```
postman/
├── clinic-local.postman_environment.json   <- import this first
├── keycloak/                 api-gateway/              eureka-server/
├── config-server/            identity-profile-service/ patient-profile-service/
├── doctor-directory-service/ appointment-service/      medical-records-service/
├── notification-service/     reviews-feedback-service/ ai-assessment-service/
├── admin-audit-service/      chat-service/             monitoring/
```

## Setup
1. Postman → **Import** → select the whole `postman` folder (environment + all collections).
2. Select the environment **Clinic - local (docker compose)** and fill the secret values:
   - `pass_admin` = `CLINIC_ADMIN_PASSWORD` from your `.env` (user `admin@clinic.tn`)
   - `pass_doctor` and `pass_patient` = `CLINIC_DEMO_PASSWORD` from your `.env`
   - `grafanaBasic` (only for the Grafana requests) = base64 of `user:password`
3. Start the stack: `docker compose --env-file .env -f infrastructure/docker-compose.yml up -d --build`

Tokens are fetched automatically from Keycloak (client `clinic-web`, password grant) the first time a request needs a role, then cached in the environment until they expire.

## Suggested order
`eureka-server` → `config-server` → `keycloak` → `api-gateway` → `identity-profile-service` → `patient-profile-service` → `doctor-directory-service` → `appointment-service` → `notification-service` (needs the appointment flow: Kafka events) → `medical-records-service` → `reviews-feedback-service` → `chat-service` → `ai-assessment-service` → `admin-audit-service` → `monitoring`.

Each folder inside a collection is also meant to be run top to bottom (variables such as `slotId`, `appointmentId`, `consultationId` are passed between requests through the environment).

## Demos worth showing
- **Circuit Breaker**: `appointment-service` → *Doctor check*. Run `docker compose ... stop doctor-directory-service`, call it again several times (`DEGRADED`), then check `monitoring` → *Circuit Breaker state*. Restart the service and wait ~15 s to see it recover.
- **Kafka**: `appointment-service` → *Book / Cancel*, then `notification-service` → *list* shows `APPOINTMENT_CANCELLED` for the patient and the doctor.
- **Config server**: `config-server` requests show the shared `clinic.config.message` property.
- **Gateway security**: `api-gateway` → *Security at the gateway* (401 / 403 / 404).

## Notes
- All business calls go through the gateway (`{{baseUrl}}` = `http://localhost:8085`). Only Eureka, Config server, Keycloak, audit writes (`:8089`), Prometheus, Tempo and Grafana are called directly because Compose publishes those ports.
- Requests marked with several accepted status codes (for example `200 or 409`) are idempotent set-up steps that may already have been done.
- `ai-assessment-service` needs the external LLM (Colab) to be reachable and can be slow.
