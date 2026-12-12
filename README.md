
# Accommodation Reservation Management MVC

A full-stack **Spring Boot MVC** web application built to manage customer accounts and associated accommodation reservations (**Hotel**, **Cabin**, and **House**). Originally modeled from an object-oriented software engineering specification, this project extends the core domain model into a relational **MySQL** persistence layer using Spring Data JPA (`SINGLE_TABLE` inheritance) and a responsive **Thymeleaf + Bootstrap 5** user interface.

---

## Table of Contents
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Domain & Business Rules](#domain--business-rules)
- [Pricing Calculation Logic](#pricing-calculation-logic)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Database Setup](#database-setup)
  - [Configuration](#configuration)
  - [Running the Application](#running-the-application)
- [UI Routes & Views](#ui-routes--views)

---

## Features
- **Account Management:** Create, view, edit, and list customer accounts (`A` + 9 characters) with validation on unique account numbers, email addresses, phone numbers, and mailing addresses.
- **Polymorphic Reservation Types:** Supports three specialized accommodation types using JPA `SINGLE_TABLE` inheritance:
  - **Hotel (`H` prefix):** Fixed at 1 bedroom, 1 bathroom, and 2 beds; tracks optional kitchenette availability.
  - **Cabin (`C` prefix):** Tracks full kitchen availability and loft presence.
  - **House (`O` prefix):** Tracks total number of floors.
- **Reservation Lifecycle Management:** Enforces `DRAFT`, `COMPLETED`, and `CANCELLED` state transitions, ensuring completed reservations cannot be cancelled and only future-dated reservations can be modified or cancelled.
- **Automated Rate & Total Price Engine:** Dynamically calculates nightly and total stay pricing based on accommodation type, square footage, and amenities upon completion.
- **Interactive Data Tables & UI:** Responsive views styled with Bootstrap 5 and enhanced with jQuery DataTables for sorting, searching, and pagination.
- **Colorized Console & File Logging:** Configured with `log4j` and `jcabi-log` to output ANSI-colored console logs, rolling text logs, and HTML audit logs.

---

## Tech Stack
- **Backend:** Java 27, Spring Boot 4.1.2 (Spring Web MVC, Spring Data JPA, Spring Validation)
- **Frontend:** Thymeleaf, Bootstrap 5.3.8, jQuery 4.0.0, DataTables 2.3.7 (via WebJars)
- **Database:** MySQL 8+ (`mysql-connector-j`)
- **Logging:** Reload4j 1.2.26, `jcabi-log` 0.24.3
- **Build Tool:** Apache Maven

---

## Domain & Business Rules

### Accounts
- **Account Number:** 10 characters total, prefixed with `A` followed by 9 characters (e.g., `A123456789`). Immutable once created; duplicates are prohibited.
- **Contact Details:** Mailing address, email address, and phone number can be updated at any time.

### Reservations
- **Reservation Number:** 10 characters total with type-specific prefixes:
  - `H` — Hotel Reservation (e.g., `H000000001`)
  - `C` — Cabin Reservation (e.g., `C000000001`)
  - `O` — House Reservation (e.g., `O000000001`)
- **Defaults & Addresses:** Defaults to `2` beds, `1` bedroom, and `1` bathroom. If `mailingAddress` is omitted (`null`), the system defaults to displaying the `physicalAddress`.
- **Status Lifecycle:**
  - Starts in `DRAFT` status; reservation price remains unset (`Pending`) until marked `COMPLETED`.
  - `CANCELLED` is only permitted if the reservation `startDate` is in the future.
  - `COMPLETED` reservations are locked and can never be cancelled or edited.

---

## Pricing Calculation Logic

Tax is included in all rates. Nightly rates are computed using the following rules:

| Component | Rule / Condition | Rate / Fee |
| :--- | :--- | :--- |
| **Base Rate** | All accommodation types | **$120.00 / night** |
| **Size Surcharge** | Lodging size `> 900` sq. ft. | **+$15.00 / night** |
| **Hotel Surcharge** | Flat hotel fee | **+$50.00 / night** |
| **Hotel Kitchenette** | If `kitchenette == true` | **+$10.00 / night** |
| **Cabin Full Kitchen** | If `fullKitchen == true` | **+$20.00 / night** |
| **Cabin Extra Bathrooms** | Per bathroom beyond the first (`bathrooms - 1`) | **+$5.00 / night** each |

$$\text{Total Reservation Price} = \text{Nightly Rate} \times \text{Number of Nights}$$

---

## Project Structure

```text
AccomodationReservationManagementMvc/
├── src/
│   ├── main/
│   │   ├── java/com/example/AccomodationReservationManagementMvc/
│   │   │   ├── controller/     # Spring MVC controllers for accounts & reservations
│   │   │   ├── model/          # JPA entities (Account, Reservation, Hotel, Cabin, House)
│   │   │   ├── repository/     # Spring Data JPA repositories
│   │   │   └── service/        # Business logic, validation, and pricing calculations
│   │   └── resources/
│   │       ├── static/css/     # Custom stylesheets (Site.css)
│   │       ├── templates/      # Thymeleaf HTML views (accounts, accountAdd, accountEdit, reservation)
│   │       ├── application.properties
│   │       └── log4j.properties
│   └── test/                   # Spring Boot & JPA test suites
├── pom.xml                     # Maven dependencies and build plugins
└── README.md
