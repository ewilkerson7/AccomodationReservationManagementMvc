# Accommodation Reservation Management System

A stand-alone Java prototype application built using Object-Oriented Programming (OOP) principles to manage customer accounts and their associated accommodation reservations. Designed with strict separation of concerns, this backend engine exposes clean interfaces for a future User Interface (UI) layer while managing local persistent storage using human-readable structured files.

---

## 📋 Table of Contents
- [Overview](#overview)
- [Features & Architecture](#features--architecture)
- [Accommodation Types & Pricing Rules](#accommodation-types--pricing-rules)
- [File Storage & Naming Conventions](#file-storage--naming-conventions)
- [Exception Handling](#exception-handling)
- [Getting Started & Testing](#getting-started--testing)

---

## 🔍 Overview

This system acts as the core data and business-logic layer for an accommodation booking platform. Upon startup, the `Manager` class automatically loads existing accounts and their linked reservations from a local directory. While the UI layer is decoupled and outside the scope of this backend prototype, the system provides all necessary public methods to query, create, modify, price, and persist accounts and reservations.

---

## 🏗️ Features & Architecture

- **Account Management:**
  - Unique account numbers (`A` followed by 9 characters, e.g., `A123456789`).
  - Stores mailing address, email address, phone number, and a list of associated reservations.
  - Supports updating contact details (`mailing address`, `phone`, `email`) at any time while keeping the account number immutable.
  - Prevents duplicate accounts and disallows account deletion.
- **Reservation Lifecycle Management:**
  - Supports **Hotel Room**, **Cabin**, and **House** reservations.
  - Reservations initialize in `DRAFT` status with a default account link of `-99` until assigned to an account.
  - Supports transitioning reservations to `COMPLETED` (which calculates and locks in the final price) or `CANCELLED` (permitted only for future-dated, non-completed reservations).
  - Prevents modifications to `COMPLETED`, `CANCELLED`, or past-dated reservations.
- **Serialization & Persistence (`toString` / File I/O):**
  - Strictly separates file I/O logic from domain models.
  - Every domain entity implements `toString()` to output formatted, human-readable text (XML or JSON) used both for console display and file serialization/deserialization.

---

## 🏡 Accommodation Types & Pricing Rules

All reservations share core attributes: Reservation Number (10 characters), Physical Address, Mailing Address (optional; defaults to physical address if `null`), Start Date, Number of Nights, Beds (default `2`), Bedrooms (default `1`), Bathrooms (default `1`), Square Footage, Price, and Status (`DRAFT`, `COMPLETED`, `CANCELLED`).

| Reservation Type | ID Prefix | Specific Attributes & Constraints | Nightly Pricing Rules (Tax Included) |
| :--- | :---: | :--- | :--- |
| **Hotel Room** | `H` | • Includes kitchenette indicator (`boolean`)<br>• **Fixed layout:** 1 bedroom, 1 bathroom, 2 beds | • Base rate: **$120/night**<br>• Size > 900 sq. ft.: **+$15/night**<br>• Flat hotel fee: **+$50/night**<br>• Kitchenette: **+$10/night** |
| **Cabin** | `C` | • Includes full kitchen indicator (`boolean`)<br>• Includes loft indicator (`boolean`) | • Base rate: **$120/night**<br>• Size > 900 sq. ft.: **+$15/night**<br>• Full kitchen: **+$20/night**<br>• Each additional bathroom (>1): **+$5/night** |
| **House** | `O` | • Includes number of floors (`int`) | • Base rate: **$120/night**<br>• Size > 900 sq. ft.: **+$15/night** |

> **Note:** Total reservation price is calculated as `Price Per Night × Number of Nights` and is finalized upon completing the reservation.

---

## 📂 File Storage & Naming Conventions

Data is persisted locally in subdirectories organized by account number under a constant root directory defined in `Manager` (e.g., `C:/tmp-umuc/accounts/`).

- **Account Directory:** `<ROOT_PATH>/<AccountNumber>/`
- **Account File:** `acc-<AccountNumber>.<ext>` (stores account metadata and associated reservation IDs only)
- **Reservation File:** `res-<ReservationNumber>.<ext>` (stores full details for a single reservation)

### Example Directory Structure
```text
C:/tmp-umuc/accounts/
└── A123456789/
    ├── acc-A123456789.txt
    ├── res-CAB12345678.txt
    └── res-HOT1245678.txt
```

---

## ⚠️ Exception Handling

The system enforces strict validation using both custom unchecked exceptions (`RuntimeException`) and standard Java exceptions:

1. **`IllegalLoadException` (Custom):** Thrown during startup if an account or reservation file cannot be found or loaded. Reports the file type (account vs. reservation), missing filename, and associated account number.
2. **`DuplicateObjectException` (Custom):** Thrown when attempting to add an account or reservation with an ID that already exists in memory.
3. **`IllegalOperationException` (Custom):** Thrown when an invalid state transition is attempted (e.g., cancelling a `COMPLETED` reservation or cancelling a reservation whose start date is in the past).
4. **Standard Java Exceptions:** Uses `IllegalArgumentException` for invalid constructor/method parameters and `IllegalStateException` when attempting to edit locked records.

---

## 🧪 Getting Started & Testing

### Prerequisites
- Java Development Kit (JDK) 11 or higher.
- Ensure the hardcoded data directory path in `Manager.java` exists on your local machine (or update the constant to match your environment) along with any sample test files.

### Running the Test Suite
The application includes a single standalone test driver class containing a `main()` method. Each test scenario is encapsulated in its own dedicated method:
1. Compile all `.java` source files:
   ```bash
   javac *.java
   ```
2. Run the test driver class:
   ```bash
   java <TestClassName>
   ```
3. To isolate specific test cases (such as file loading, price calculation, or custom exception triggers), comment out the unwanted test method calls inside `main()`.
