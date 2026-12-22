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

```text
User (abstract: name, phone, email, getRole())
├── Customer (customerId)
└── Driver (driverId, licenseNumber)

Cab (cabId, cabNumber, cabType, status, assignedDriverId ──▶ Driver)

Booking (bookingId, pickup, drop, distanceKm, fare, status, createdAt)
├── customer ──▶ Customer
└── cab      ──▶ Cab
```

| Class | Role |
| ----- | ---- |
| `User` | Abstract base class defining shared contact fields and abstract `getRole()`. |
| `Customer` | Extends `User` with `customerId`. |
| `Driver` | Extends `User` with `driverId` and `licenseNumber`. |
| `Cab` | Fleet vehicle with type, availability status, and optional `assignedDriverId`. |
| `Booking` | Links a `Customer` and `Cab` with route, distance, fare, timestamp, and `BookingStatus` enum. |
| `DataManager` | Centralized in-memory store, fare calculator, duplicate/safety checks, demo seeder, and serialization. |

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
├── docs/                                   # Application screenshots for README
├── .gitignore
└── README.md
```

## Planned Improvements

- Replace file serialization with **SQLite / MySQL via JDBC**
- Add user authentication with hashed passwords for true per-user sessions
- Integrate an external distance/maps API for automatic route distance calculation
- Add unit tests (JUnit 5) for `DataManager` and fare/state transition logic

## Screenshots

### Home Screen
![Home Screen](docs/home.png)

### Customer Portal
![Customer Portal](docs/customer-portal.png)

### Book a Cab
![Book a Cab](docs/book-cab.png)

### Active Ride Requests (Driver Portal)
![Active Ride Requests](docs/ride-requests.png)

### Cab Management
![Cab Management](docs/cab-management.png)
