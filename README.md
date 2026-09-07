# 💈 SlotSaloon Mobile — Enterprise Salon Operating System (Android Java)

[![Platform](https://img.shields.io/badge/Platform-Android_Native_Java-green?style=for-the-badge&logo=android)](https://github.com/SadeeshaJayaweera/SlotSaloon-Mobile-)
[![Security](https://img.shields.io/badge/Security-Zero--Trust_AES--256--GCM-emerald?style=for-the-badge)](docs/security/zero-trust-mobile.md)
[![Architecture](https://img.shields.io/badge/Architecture-Multi--Resource_Scheduling-blue?style=for-the-badge)](docs/architecture/overview.md)
[![Integrations](https://img.shields.io/badge/Connectors-Square_Fresha_Phorest_Mindbody-purple?style=for-the-badge)](docs/architecture/integration-protocols.md)
[![Release](https://img.shields.io/badge/Release-v3.0.0_Enterprise_Mobile-gold?style=for-the-badge)](https://github.com/SadeeshaJayaweera/SlotSaloon-Mobile-)

> **SlotSaloon Mobile** is the native Android Java enterprise client for the [SlotSaloon Operating System](https://github.com/SadeeshaJayaweera/SlotSaloon). Engineered with a zero-trust cryptographic core, multi-resource concurrent scheduling, dynamic clinical triage, and conversational AI booking assistance.

---

## 🏛️ Enterprise System Architecture

```mermaid
graph TD
    subgraph UI ["📱 Native Android Presentation Layer"]
        A[SplashActivity / BiometricPrompt] --> B[DashboardActivity]
        B --> C[SmartBookingWizardActivity - 6 Steps]
        B --> D[SalonAiConciergeActivity - NLP Assistant]
        B --> E[StaffListActivity & ServiceCatalogActivity]
        B --> F[BillingLedgerActivity & SettingsActivity]
    end

    subgraph Business ["⚙️ Domain & Engine Core"]
        C --> G[DecisionTreeEngine & ContraindicationDetector]
        C --> H[PatchTestValidator - 48h Clinical Window]
        C --> I[MultiResourceScheduler - Stylist + Chair + Equip]
        C --> J[OptimisticLockManager & DistributedHoldTimer]
        D --> K[SalonAiAssistantEngine]
    end

    subgraph Security ["🔒 Zero-Trust Security Core"]
        L[AndroidKeyStore] --> M[AesGcmCipher AES-256-GCM]
        M --> N[SecureStorage EncryptedSharedPreferences]
        O[MerkleTree & AuditLedger] --> P[Tamper-Evident SHA-256 Chain]
        Q[SecurityGuard] --> R[Root & Debug Detection + SSL Pinning]
    end

    subgraph Data ["💾 Offline-First Data & Sync Engine"]
        S[SalonRepository] --> T[(Room Database SQLite)]
        S --> U[ApiClient Retrofit & OkHttp]
        U --> V[SlotSaloon Next.js Enterprise API]
        W[WorkManager Workers] --> X[Square / Fresha / Phorest / Mindbody]
    end

    G --> O
    I --> J
    J --> S
    C --> O
```

---

## 🌟 Core Architectural Pillars

### 1. Zero-Trust Mobile Security Core
* **Hardware-Backed Cryptography**: Utilizes `AndroidKeyStore` with `AES-256-GCM` authenticated envelope encryption. Ciphertexts are authenticated using 128-bit tags and associated authenticated data (AAD).
* **Biometric Authorization**: Integrated with AndroidX `BiometricPrompt` supporting `BIOMETRIC_STRONG` with hardware StrongBox key authentication.
* **Merkle-Chained Local Audit Ledger**: All sensitive client actions (bookings, cancellations, waiver signings, staff access) are hashed using SHA-256 and chained in an immutable append-only Merkle ledger (`AuditLedger.java`), providing tamper-evident forensic guarantees.
* **Certificate Pinning & Anti-Tamper**: Enforces SHA-256 TLS public key pinning and automated detection of rooted environments, emulators, and debugger hooks via `SecurityGuard.java`.

### 2. Smart Clinical Triage & 48-Hour Patch Test Engine
* **DAG Decision Tree Traversal**: `DecisionTreeEngine.java` traverses directed acyclic graph question sets with dynamic skip-logic (`SkipLogicEvaluator.java`).
* **Contraindication Interception**: `ContraindicationDetector.java` scans client answers for chemical dye contraindications (severe dermatitis, previous PPD reactions, henna clash) and disqualifies high-risk chemical treatments.
* **48-Hour Patch Test Enforcement**: Clinical safety protocol enforcing strict 48-hour expiration timers (`PatchTestValidator.java`) before chemical color and bleach appointments can be confirmed.
* **Digital Touch Waiver Signing**: `SignaturePadView.java` captures high-fidelity finger/stylus canvas strokes, generating Base64 vector signatures cryptographically bound via `RsaSigner.java`.

### 3. Multi-Resource Scheduling Solver & Concurrency
* **3-Way Concurrent Constraint Solver**: `MultiResourceScheduler.java` concurrently solves for `Stylist Availability + Chair Capacity + Specialized Equipment Availability`.
* **Gap Minimization & Orphan Slot Prevention**: `OrphanSlotPreventer.java` eliminates unusable 15-minute schedule fragments, maintaining high stylist seat utilization.
* **Optimistic Concurrency & Hold Leases**: `OptimisticLockManager.java` verifies version headers to prevent race condition double-bookings, backed by a 10-minute temporary reservation lease (`DistributedHoldTimer.java`).
* **Offline-First Room Database**: Local SQLite storage backed by Android Room (`SalonDatabase.java`, `BookingDao`, `StaffDao`, `ServiceDao`) supporting transactional caching and offline resilience.
* **Resilience Finite Automaton**: 3-state `CircuitBreaker.java` (CLOSED, OPEN, HALF_OPEN), `ExponentialBackoff.java` with full jitter, and `DeadLetterQueue.java`.

### 4. Native Luxury Mobile UI/UX & AI Concierge
* **Obsidian & Amber Gold Design System**: High-contrast, dark luxury salon palette (`#0F172A` obsidian background, `#D97706` amber primary, `#F59E0B` gold accents) exceeding WCAG AA accessibility contrast ratios (> 4.5:1).
* **6-Step Smart Booking Wizard (`SmartBookingWizardActivity.java`)**:
  1. `StepBranchServiceFragment`: Branch dropdown & service selection with LKR pricing.
  2. `StepStylistFragment`: Specialist list with ratings or "Any Available Stylist".
  3. `StepSlotGridFragment`: Interval-calculated morning/afternoon/evening slots.
  4. `StepAddonFragment`: Upsell treatment upgrades (Olaplex, scalp exfoliation, gloss glaze).
  5. `StepTriageFragment`: Health intake screening, 48h patch test alert, and digital waiver.
  6. `StepConfirmationFragment`: Transparent receipt in LKR, client contact form, and founding salon waiver indicator.
* **SlotSaloon AI Concierge (`SalonAiConciergeActivity.java`)**: Conversational assistant offering advice on hair care, booking slots, stylist profiles, and clinical guidelines.
* **Operational Salon Dashboard (`DashboardActivity.java`)**: Real-time revenue counter, active appointment metrics, live schedule feed, quick walk-in client booking modal, and quick navigation bar.

### 5. Universal PMS/SMS Connectors & Background Sync
* **Practice Management Sync**: Universal bidirectional adapters for **Square**, **Fresha**, **Phorest**, and **Mindbody**.
* **Android WorkManager**: Background workers for periodic Google Calendar synchronization (`GoogleCalendarSyncWorker.java`), 48h patch test reminder push notifications (`PatchTestReminderWorker.java`), and offline transaction queue flushing (`OfflineQueueWorker.java`).

---

## 📂 Project Structure

```
SlotSaloon-Mobile/
├── app/
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/slotsaloon/mobile/
│   │   │   ├── SlotSaloonApplication.java           # Security & Keystore bootstrap
│   │   │   ├── ai/                                  # AI Concierge & Chat models
│   │   │   │   ├── ChatMessage.java
│   │   │   │   └── SalonAiAssistantEngine.java
│   │   │   ├── concurrency/                         # Optimistic locks & 10m hold leases
│   │   │   │   ├── DistributedHoldTimer.java
│   │   │   │   ├── IdempotencyFilter.java
│   │   │   │   └── OptimisticLockManager.java
│   │   │   ├── data/
│   │   │   │   ├── local/                           # Room Database, DAOs & Entities
│   │   │   │   │   ├── SalonDatabase.java
│   │   │   │   │   ├── dao/                         # BookingDao, TriageDao
│   │   │   │   │   └── entity/                      # BookingEntity, StaffEntity, ServiceEntity
│   │   │   │   ├── model/                           # Domain POJOs (Salon, Branch, Staff, Service...)
│   │   │   │   ├── remote/                          # Retrofit ApiClient & SalonApiService
│   │   │   │   │   ├── ApiClient.java
│   │   │   │   │   └── SalonApiService.java
│   │   │   │   └── repository/                      # SalonRepository & DemoDataProvider
│   │   │   ├── integrations/                        # Universal PMS Connectors
│   │   │   │   ├── SquareSyncService.java
│   │   │   │   ├── FreshaConnector.java
│   │   │   │   ├── PhorestAdapter.java
│   │   │   │   └── MindbodyBridge.java
│   │   │   ├── resilience/                          # CircuitBreaker, ExponentialBackoff, DLQ
│   │   │   ├── scheduling/                          # MultiResourceScheduler & OrphanSlotPreventer
│   │   │   ├── security/
│   │   │   │   ├── audit/                           # MerkleTree, AuditLedger & Sha256Hasher
│   │   │   │   ├── auth/                            # AuthTokenManager & SessionContext
│   │   │   │   ├── biometric/                       # BiometricAuthManager (StrongBox)
│   │   │   │   └── crypto/                          # AesGcmCipher, KeyStoreHelper, MasterKeyProvider
│   │   │   ├── triage/                              # DecisionTreeEngine, PatchTestValidator
│   │   │   ├── ui/
│   │   │   │   ├── adapters/                        # BookingAdapter, StaffAdapter, ServiceAdapter...
│   │   │   │   ├── ai/                              # SalonAiConciergeActivity
│   │   │   │   ├── auth/                            # SplashActivity, LoginActivity, RegisterActivity
│   │   │   │   ├── billing/                         # BillingLedgerActivity
│   │   │   │   ├── dashboard/                       # DashboardActivity
│   │   │   │   ├── services/                        # ServiceCatalogActivity
│   │   │   │   ├── settings/                        # SettingsActivity
│   │   │   │   ├── staff/                           # StaffListActivity
│   │   │   │   ├── util/                            # CurrencyFormatter (LKR)
│   │   │   │   ├── views/                           # SignaturePadView custom view
│   │   │   │   └── wizard/                          # SmartBookingWizardActivity & 6 Step Fragments
│   │   │   └── workers/                             # GoogleCalendarSyncWorker, PatchTestReminderWorker
│   │   └── res/
│   │       ├── drawable/                            # Luxury gradients, card backgrounds, vectors
│   │       ├── layout/                              # Activity, fragment and item XML layouts
│   │       ├── mipmap-anydpi-v26/                   # Adaptive launcher icons
│   │       ├── values/                              # strings.xml, colors.xml, themes.xml, dimens.xml
│   │       └── xml/                                 # network_security_config.xml, data_extraction_rules.xml
│   ├── src/test/                                    # Unit & Regression Test Suite
│   └── build.gradle                                 # App-level dependencies & ProGuard rules
├── docs/                                            # Architecture blueprints & security reports
├── build.gradle                                     # Root Gradle configuration
├── settings.gradle                                  # Module configuration
├── gradlew                                          # Gradle executable wrapper
└── README.md
```

---

## ⚡ Quick Start & Setup Guide

### Prerequisites
* **Java Development Kit (JDK)**: Version 17 or higher (`OpenJDK 17 / 21`).
* **Android Studio**: Version Hedgehog (2023.1.1) or newer.
* **Android SDK**: Compile SDK `34`, Minimum SDK `26` (Android 8.0 Oreo+).

### Building & Running
```bash
# Clone the repository
git clone https://github.com/SadeeshaJayaweera/SlotSaloon-Mobile-.git
cd SlotSaloon-Mobile-

# Build debug APK using Gradle wrapper
./gradlew assembleDebug

# Run unit and regression test suite
./gradlew test
```

### Pre-Configured Demo Workspace
* **Salon Name**: The Crown Saloon — Colombo Flagship
* **Operating Hours**: Monday – Sunday (9:00 AM – 7:00 PM)
* **Currency**: Sri Lankan Rupee (`LKR`)
* **Platform Fee Status**: 0% Waived (`Founding Salon Partner Status`)
* **Stylists**: Roshan Perera (Master Stylist), Dilani Fernando (Color Specialist), Kavinda Silva (Artistic Director), Anuki Jayasuriya (Therapist)

---

## 🛡️ Security & Compliance Standards
* **OWASP Mobile Top 10**: 100% compliant with hardware key storage, biometric StrongBox binding, certificate pinning, and zero cleartext traffic.
* **Cryptographic Ciphers**: AES-256-GCM authenticated encryption with 96-bit IVs and 128-bit authentication tags.
* **Auditability**: Merkle-chained SHA-256 hash log prevents post-facto tampering with appointment records or client signatures.
