# 💈 SlotSaloon Mobile — Enterprise Android Operating System

[![Platform](https://img.shields.io/badge/Platform-Android_Native_Java-green?style=for-the-badge&logo=android)](https://github.com/SadeeshaJayaweera/SlotSaloon-Mobile-)
[![Security](https://img.shields.io/badge/Security-Zero--Trust_AES--256--GCM-emerald?style=for-the-badge)](docs/security/zero-trust-mobile.md)
[![Architecture](https://img.shields.io/badge/Architecture-Multi--Resource_Scheduling-blue?style=for-the-badge)](docs/architecture/overview.md)
[![Integrations](https://img.shields.io/badge/Connectors-Square_Fresha_Phorest_Mindbody-purple?style=for-the-badge)](docs/architecture/integration-protocols.md)
[![Release](https://img.shields.io/badge/Release-v3.0.0_Enterprise_Mobile-gold?style=for-the-badge)](https://github.com/SadeeshaJayaweera/SlotSaloon-Mobile-)

Native Android Mobile Application in Java for the [SlotSaloon Enterprise Salon Platform](https://github.com/SadeeshaJayaweera/SlotSaloon).

## 🌟 Core Mobile Architecture

1. **Zero-Trust Mobile Security Core**:
   - Hardware-backed `AndroidKeyStore` with AES-256-GCM envelope encryption.
   - `BiometricPrompt` integration with StrongBox cryptographic authorization.
   - Merkle-chained tamper-evident local audit ledger with SHA-256 integrity checks.
   - TLS certificate pinning with SHA-256 digest validation and cleartext traffic blocking.
   - Anti-tampering heuristics (root detection, debug detection, emulator sanity checks).

2. **Smart Clinical Triage & Screening Engine**:
   - Directed Acyclic Graph (DAG) decision tree traversal with dynamic skip logic.
   - Contraindication detection for chemical clashes (PPD allergy, bleach damage).
   - 48-hour patch test enforcement module with countdown reminders.
   - Digital waiver touch signing with RSA cryptographic seal binding.

3. **Multi-Resource Scheduling & Concurrency Solver**:
   - 3-Way concurrent constraint satisfaction (Stylist + Chair + Equipment).
   - Interval-tree slot calculation with gap-minimization and orphan slot prevention.
   - Optimistic locking with 10-minute temporary reservation leases.
   - Offline-first Room database with transactional DAOs.
   - 3-state `CircuitBreaker`, `ExponentialBackoff`, and `DeadLetterQueue`.

4. **Native Android UI/UX & AI Concierge**:
   - Luxury dark obsidian theme (`#0F172A`) with amber gold accents (`#D97706`).
   - 6-step Smart Booking Wizard with smooth progress tracking.
   - In-app SlotSaloon AI Concierge with natural language chat guidance.
   - Real-time salon dashboard displaying live LKR revenue and appointment schedules.

5. **Universal Practice Management System (PMS) Connectors**:
   - Square, Fresha, Phorest, Mindbody bidirectional synchronization.
   - Android `WorkManager` workers for periodic background calendar sync.

## 🛠️ Project Structure

```
SlotSaloon-Mobile/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/slotsaloon/mobile/
│   │   │   ├── SlotSaloonApplication.java
│   │   │   ├── security/        # KeyStore, AES-GCM, Biometrics, Merkle Audit
│   │   │   ├── triage/          # Decision Tree, Contraindications, Waivers
│   │   │   ├── scheduling/      # Multi-Resource Solver, TimeSlots, Buffers
│   │   │   ├── concurrency/     # Optimistic Locking, Hold Timers
│   │   │   ├── data/            # Room Database, DAOs, Entities, Models
│   │   │   ├── resilience/      # Circuit Breaker, Exponential Backoff, DLQ
│   │   │   ├── integrations/    # Square, Fresha, Phorest, Mindbody
│   │   │   ├── ai/              # AI Concierge Assistant Engine
│   │   │   ├── ui/              # Splash, Login, Dashboard, Wizard, Staff, Billing
│   │   │   └── workers/         # WorkManager background sync workers
│   │   └── res/                 # Layouts, drawables, colors, strings, themes
│   └── src/test/                # JUnit & regression test suite
├── docs/                        # Architecture, security, and protocol guides
└── build.gradle                 # Gradle root build configuration
```
