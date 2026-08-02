# SMART MEETING ROOM SCHEDULER

A production-grade Java 21 & Spring Boot 3.3 web application for managing meeting rooms, scheduling reservations, detecting conflicts using binary search, suggesting next available slots, and optimizing daily meeting schedules using greedy algorithms.

---

## 🚀 Key Features

- **Room Management**: Create, view, and delete meeting rooms with capacity validation.
- **Booking Management**: Book meeting rooms, view current bookings (filtered by user/role), and cancel bookings securely.
- **Binary Search Conflict Detection**: $O(\log n)$ interval conflict detection algorithm to prevent overlapping reservations.
- **Next Available Slot Finder**: $O(n)$ search algorithm suggesting the earliest free time slot of requested duration.
- **Greedy Schedule Optimizer**: $O(n \log n)$ activity selection algorithm maximizing non-overlapping meetings for any given set of requests.
- **Stateless JWT Security**: Spring Security with JWT authentication, BCrypt password hashing, and role-based access control (`ROLE_ADMIN`, `ROLE_EMPLOYEE`).
- **Data Integrity & Concurrency**: Optimistic locking (`@Version`), transaction management, and robust input validation.
- **Responsive UI**: Simple, responsive HTML/CSS/JavaScript frontend communicating with REST APIs via fetch with JWT tokens.

---

## 🏛️ Application Architecture

```
com.example.meetingscheduler
├── algorithm        # Core algorithmic implementations (Binary Search, Greedy Optimizer, Next Slot)
├── config           # Security and DataSeeder configuration
├── controller       # Spring MVC & REST Controllers
├── dto              # Data Transfer Objects with Bean Validation annotations
├── entity           # JPA Entities (Room, Booking)
├── exception        # Global exception handler & domain exceptions
├── repository       # Spring Data JPA Repositories
├── security         # JWT Filters, Tokens, UserDetailsService, Auth Controller
├── service          # Business logic and transaction management
└── util             # Utility helpers
```

---

## 🧮 Algorithms & Complexity Analysis

| Feature | Algorithm Strategy | Time Complexity | Space Complexity |
| :--- | :--- | :--- | :--- |
| **Conflict Detection** | Binary Search on sorted start times + neighbor overlap check | $O(\log n)$ | $O(1)$ |
| **Next Slot Suggestion** | Linear scan starting from candidate time | $O(n)$ | $O(1)$ |
| **Schedule Optimizer** | Greedy Activity Selection (sorting by end time) | $O(n \log n)$ | $O(n)$ |

---

## 🔐 Authentication & Demo Credentials

The application seeds default users on startup:

| Username | Password | Role | Permissions |
| :--- | :--- | :--- | :--- |
| `admin` | `password` | `ADMIN` | Manage rooms, view all bookings, delete any booking |
| `employee` | `password` | `EMPLOYEE` | View rooms, create bookings, view & delete own bookings |

### JWT Token Usage
Send the JWT token in request headers for protected endpoints:
```http
Authorization: Bearer <your_jwt_token>
```

---

## 📡 API Documentation

### Authentication & Security Endpoints (`/api/auth`)
- `POST /api/auth/register`: Register new user with specified role (`ADMIN` or `EMPLOYEE`).
- `POST /api/auth/login`: Authenticate standard username/password and receive Bearer JWT token.
- `POST /api/auth/google`: Authenticate via Google OAuth2 / Gmail ID token. Auto-registers new Google users and returns JWT token.

### Rooms
- `GET /api/rooms` — List all meeting rooms (`ADMIN`, `EMPLOYEE`).
- `POST /api/rooms` — Create a new meeting room (`ADMIN`).
- `DELETE /api/rooms/{id}` — Delete a meeting room (`ADMIN`).

### Bookings & Availability
- `GET /api/bookings` — List bookings (All for `ADMIN`, user's own for `EMPLOYEE`).
- `POST /api/bookings` — Create a new room booking (`ADMIN`, `EMPLOYEE`).
- `DELETE /api/bookings/{id}` — Cancel a booking (`ADMIN` or booking owner).
- `GET /api/rooms/{id}/availability?date=YYYY-MM-DD` — View room bookings and free slots for a date.
- `GET /api/rooms/{id}/next-slot?start=ISO_DATE_TIME&durationMinutes=60` — Get next available slot.
- `POST /api/schedule/optimize` — Optimize a list of meeting requests (`ADMIN`, `EMPLOYEE`).

---

## 🧪 Testing & Verification

Run the full automated test suite including unit, integration, and controller tests:

```bash
mvn clean test
```

### Test Highlights
- **`BookingSchedulerAlgorithmTest`**: Validates binary search conflict detection, neighboring interval boundaries, next slot generation, and greedy activity selection.
- **`BookingControllerIntegrationTest`**: End-to-end REST API integration testing with MockMvc and Spring Security.
- **`BookingRepositoryTest`**: Data JPA persistence and query verification.

---

## 💻 How to Run Locally

### Prerequisites
- **Java 21** or later
- **Apache Maven 3.8+**

### Steps
1. Clone or download the repository.
2. Build and start the Spring Boot server:
   ```bash
   mvn spring-boot:run
   ```
3. Open your browser and navigate to:
   ```
   http://localhost:8080/
   ```
4. Log in using your Google Account / Gmail ID (e.g. `sunil.singh.030250@gmail.com`).

### 🔑 Google OAuth Client Setup (Optional for Popup Button)
If you wish to use Google's native SDK popup button:
1. Go to [Google Cloud Console](https://console.cloud.google.com/) > **APIs & Services** > **Credentials**.
2. Create an **OAuth 2.0 Client ID** (Web application).
3. Set **Authorized JavaScript Origins** to `http://localhost:8080`.
4. In `src/main/resources/templates/login.html`, replace `YOUR_GOOGLE_CLIENT_ID.apps.googleusercontent.com` with your generated Client ID.
