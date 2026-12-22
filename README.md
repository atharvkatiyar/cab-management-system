# Cab Management System

A desktop **Cab Management System** built with **Java** and **Swing**, demonstrating core Object-Oriented Programming (OOP) principles, input validation, complete ride lifecycle handling, and local data persistence with zero external dependencies.

## Features

### Home Portal
- Live summary dashboard displaying registered customers, drivers, available cabs, and bookings.
- One-click navigation to **Customer Portal** and **Driver & Fleet Portal**.
- Built-in **Reset Demo Data** option to restore clean sample records anytime.

### Customer Portal
- **Book a Cab**: Select a customer, route, cab type (`Mini`, `Sedan`, `SUV`), available cab (with assigned driver), and trip distance. Computes fare dynamically using base fare + per-km rate with a live breakdown.
- **Manage Customers**: Full CRUD with regex validation for name, 10-digit phone, and email, plus duplicate checks and protection against deleting customers with active bookings.
- **My Rides**: Filter bookings by customer, view full route/driver/fare/timestamp details, and cancel `BOOKED` rides (automatically releasing the cab back to `Available`).
- **Payments Summary**: Filter by customer and view separate **Paid (Completed)** and **Pending (Active)** totals while excluding cancelled rides.

### Driver & Fleet Portal
- **Ride Requests**: Manage active (`BOOKED` / `IN_PROGRESS`) bookings with real state transitions: **Start Ride**, **Complete Ride**, and **Cancel Ride**. Completing or cancelling automatically sets the cab back to `Available`.
- **All Rides History**: Filter full booking history by driver and status.
- **Earnings Summary**: Tracks completed earnings, completed/active/cancelled ride counts, and average fare (overall or per driver).
- **Manage Drivers**: Full CRUD with phone, email, and driving license validation, duplicate prevention, and safe deletion (unassigns deleted drivers from cabs).
- **Manage Cabs**: Full CRUD with **Assigned Driver** persistence, duplicate plate detection, and active-booking delete protection.

## Fare Structure

| Cab Type | Base Fare | Rate per km |
| -------- | --------- | ----------- |
| Mini     | ₹50       | ₹12/km      |
| Sedan    | ₹80       | ₹18/km      |
| SUV      | ₹120      | ₹24/km      |

## Architecture & OOP Concepts

```mermaid
classDiagram
    class User {
        <<abstract>>
        -String name
        -String phone
        -String email
        +getRole()* String
    }
    class Customer {
        -String customerId
        +getRole() String
    }
    class Driver {
        -String driverId
        -String licenseNumber
        +getRole() String
    }
    class Cab {
        -int cabId
        -String cabNumber
        -String cabType
        -String status
        -String assignedDriverId
    }
    class Booking {
        -String bookingId
        -Customer customer
        -Cab cab
        -BookingStatus status
        -double distanceKm
        -double fare
        -String createdAt
    }
    User <|-- Customer
    User <|-- Driver
    Booking --> Customer
    Booking --> Cab
    Cab --> Driver : assignedDriverId
```

- **Abstraction & Inheritance**: `User` abstract base class extended by `Customer` and `Driver`.
- **Polymorphism**: Overridden `getRole()` and `toString()` methods across domain models.
- **Encapsulation**: Private model fields with getters/setters and centralized state mutations inside `DataManager`.
- **Enums**: `Booking.BookingStatus` (`BOOKED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`).
- **Centralized Persistence**: Auto-saves to `data/cab_data.obj` via Java serialization (gitignored so no local/personal data is ever committed). On first launch, realistic fictional demo records are seeded automatically.

## Requirements

- **Java JDK 21 or newer** (tested on JDK 27; no external libraries required)

## How to Run

### Using Terminal (CLI)

```bash
# 1. Clone the repository
git clone https://github.com/<your-username>/<repo-name>.git
cd <repo-name>

# 2. Compile source files
javac -d bin src/cabmanagement/*.java

# 3. Run the application
java -cp bin cabmanagement.Main
```

### Using Eclipse / IntelliJ IDEA
1. Import the project folder as a Java project with `src` marked as the source folder.
2. Run `cabmanagement.Main`.

## Project Structure

```text
Cab_management/
├── src/
│   └── cabmanagement/
│       ├── Main.java                       # Entry point & role selection home screen
│       ├── UITheme.java                    # Shared taxi-themed styling & UI helpers
│       ├── DataManager.java                # In-memory store, fare logic, seeding & serialization
│       ├── User.java                       # Abstract base class for users
│       ├── Customer.java                   # Customer model
│       ├── Driver.java                     # Driver model
│       ├── Cab.java                        # Cab model with assigned driver link
│       ├── Booking.java                    # Booking model with status enum & timestamp
│       ├── BookCab.java                    # Ride booking & live fare calculator screen
│       ├── CustomerDashboard.java          # Customer portal, rides & payments dialogs
│       ├── CustomerProfileManagement.java  # Customer CRUD screen
│       ├── DriverDashboard.java            # Driver portal, ride lifecycle & earnings dialogs
│       ├── DriverProfileForm.java          # Driver CRUD screen
│       └── CabManagementFrame.java         # Cab fleet CRUD & driver assignment screen
├── .gitignore
└── README.md
```

## Planned Improvements

- Replace file serialization with **SQLite / MySQL via JDBC**
- Add user authentication with hashed passwords for true per-user sessions
- Integrate an external distance/maps API for automatic route distance calculation
- Add unit tests (JUnit 5) for `DataManager` and fare/state transition logic

## Screenshots

> Add 2–3 screenshots in a `docs/` folder (Home, Book a Cab, Driver Ride Requests) and link them here to make the repository even more engaging.
