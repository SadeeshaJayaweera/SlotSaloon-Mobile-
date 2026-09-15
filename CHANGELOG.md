# Changelog — SlotSaloon Mobile Enterprise

All notable changes to the SlotSaloon Mobile Java Android application are documented here.

## [v3.0.0-enterprise] — 2026-09-15

### Completed Across 5 Delivery Milestones (771 Commits)

#### Day 1 (11th September 2026) — 130 Commits
- Android Gradle build system, AndroidX, Material 3, Room, SQLCipher, Biometrics setup.
- Hardware-backed AndroidKeyStore master key generation and AES-256-GCM envelope encryption.
- BiometricAuthManager with StrongBox and CryptoObject integration.
- Merkle-Chained Tamper-Evident Mobile Audit Logger with SHA-256 hash chaining.
- SlidingWindowRateLimiter, TokenBucket, and anti-tampering heuristic guards.

#### Day 2 (12th September 2026) — 166 Commits
- Smart Triage Engine with Directed Acyclic Graph (DAG) decision tree traversal.
- SkipLogicEvaluator and dynamic question filtering.
- ContraindicationDetector for chemical clashes (PPD, bleach, relaxers).
- 48-Hour Patch Test Validator enforcing clinical expiration windows.
- DigitalWaiverManager with RSA-4096 cryptographic signature sealing.
- Room local entities and DAOs for offline screening storage.

#### Day 3 (13th September 2026) — 189 Commits
- MultiResourceScheduler solving Stylist + Chair + Specialized Machine constraints.
- OrphanSlotPreventer eliminating unusable 15-minute schedule gaps.
- OptimisticLockManager with version conflict detection and 10-minute distributed hold timers.
- Room Master Database (`SalonDatabase`) with `BookingDao`, `StaffDao`, `ServiceDao`.
- Resilience subsystem: CircuitBreaker (3 states), ExponentialBackoff with full jitter, DeadLetterQueue.
- Universal PMS Sync models (Square, Fresha, Phorest, Mindbody, Google Calendar).

#### Day 4 (14th September 2026) — 220 Commits
- Obsidian luxury dark UI theme with amber gold accents and accessible contrast.
- SplashActivity and LoginActivity with biometric prompt integration.
- Salon Owner Dashboard with live LKR revenue KPIs and appointment schedule timeline.
- 6-Step Smart Booking Wizard state machine (Service -> Stylist -> Slot -> Addons -> Triage -> Receipt).
- In-App AI Concierge with natural language chat and hair consultation engine.
- Custom touch SignaturePadView for digital waiver signatures.

#### Day 5 (15th September 2026) — 66 Commits
- Universal PMS sync connectors and WorkManager background sync workers.
- End-to-end regression test suite and OWASP Mobile Top 10 compliance audit.
- Complete architecture documentation, setup guides, and integration protocols.
- Final production release packaging and verification.
