# SlotSaloon Backend API (`v3.0.0`)

Zero-dependency Node.js REST API matching `SalonApiService.java` 1-to-1, with atomic JSON persistence, scrypt password hashing, HMAC-SHA256 JWT tokens, multi-resource slot calculation, booking conflict detection, clinical triage storage, live AI concierge, and a SHA-256 hash-chained audit ledger.

## Quick Start

```bash
cd backend
npm start        # http://localhost:4000
npm test         # runs automated integration tests (node --test)
```

### Demo Credentials
- **Email**: `owner@thecrownsaloon.lk`
- **Password**: `crown1234`

### Android Emulator Base URL
Use `ApiClient.setBaseUrl(ApiClient.DEFAULT_LOCAL_URL)` (`http://10.0.2.2:4000/`) when testing against the local backend.

## API Endpoints

| Method | Route | Description |
|--------|-------|-------------|
| `GET` | `/api/health` | Health check, entity counts & audit chain verification |
| `POST` | `/api/auth/login` | Authenticate user, returns JWT access + refresh tokens |
| `POST` | `/api/auth/register` | Register a new salon workspace & main branch |
| `GET/PUT` | `/api/salons/:slug` | Fetch or update salon profile |
| `GET/POST` | `/api/branches` | List or create branches |
| `GET/POST` | `/api/staff` | List or add stylists |
| `PUT/DELETE` | `/api/staff/:id` | Update or remove a stylist |
| `GET/POST` | `/api/services` | List (optional `?category=`) or add services |
| `PUT/DELETE` | `/api/services/:id` | Update or delete a service |
| `GET` | `/api/slots` | Multi-resource available slots (`?date=&serviceId=&branchId=&stylistId=`) |
| `GET/POST` | `/api/bookings` | List or create bookings (with conflict detection & idempotent upsert) |
| `PATCH` | `/api/bookings/:id/status` | Transition booking status (`PENDING`/`CONFIRMED`/`COMPLETED`/`CANCELLED`) |
| `GET/DELETE` | `/api/bookings/:id` | Fetch or delete a booking |
| `GET` | `/api/ledger` | Billing ledger entries + revenue/waived/payable summary |
| `GET/POST` | `/api/triage` | List or store clinical triage waivers |
| `POST` | `/api/assistant/chat` | Live-data-aware AI concierge reply |
| `GET` | `/api/audit` | SHA-256 hash-chained audit ledger & integrity check |
