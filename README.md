# 📅 SMART MEETING ROOM SCHEDULER

A production-grade, highly performant Java 21 & Spring Boot 3.3 web application for managing meeting rooms, scheduling reservations, detecting conflicts using logarithmic binary search, suggesting next available free slots, and optimizing daily meeting schedules using greedy activity selection algorithms.

---

## 🚀 Key Features

- **🏢 Room Management**: Create, view, and delete meeting rooms with capacity validation and optimistic concurrency control (`@Version`).
- **📅 Booking Management**: Book meeting rooms, view current bookings filtered by user role/ownership, and cancel bookings securely.
- **⚡ Binary Search Conflict Detection**: $O(\log n)$ interval conflict detection algorithm operating on sorted reservation timelines to prevent double bookings.
- **🔍 Next Available Slot Finder**: $O(n)$ search algorithm suggesting the earliest non-overlapping time slot of requested duration.
- **🧠 Greedy Schedule Optimizer**: $O(n \log n)$ activity selection algorithm maximizing the number of non-overlapping meetings for any given set of requests.
- **🔐 Stateless JWT & Google OAuth2 Security**: Spring Security with JWT authentication, BCrypt password hashing, Google OAuth2 ID token verification, and role-based access control (`ROLE_ADMIN`, `ROLE_EMPLOYEE`).
- **🛡️ Data Integrity & Concurrency**: Optimistic locking (`@Version`), declarative transaction management (`@Transactional`), and bean validation.
- **🎨 Glassmorphic Responsive Web UI**: Modern, sleek UI built with HTML5, CSS3, JavaScript (Fetch API with JWT headers), and Thymeleaf templates.

---

## 🏛️ System Architecture

### 1. High-Level Architecture Diagram

```mermaid
graph TD
    subgraph Client Layer
        UI["Web Browser / Client UI<br/>(Thymeleaf + JS + CSS)"]
        TokenStore["Local Storage<br/>(Bearer JWT Token)"]
    end

    subgraph Security Layer
        Filter["JwtAuthenticationFilter"]
        SecConfig["SecurityConfig<br/>(Stateless Session)"]
        AuthSvc["AuthService<br/>(BCrypt / Google Token Verifier)"]
        JwtUtil["JwtUtil<br/>(HS256 Signing)"]
    end

    subgraph API Layer
        PageCtrl["PageController<br/>(SSR Web Routes)"]
        AuthCtrl["AuthController<br/>(/api/auth/*)"]
        BookingCtrl["BookingController<br/>(/api/*)"]
    end

    subgraph Service & Algorithmic Layer
        BookingSvc["BookingService"]
        Algo["BookingSchedulerAlgorithm"]
        BS["Binary Search Conflict Detector<br/>O(log n)"]
        NAS["Next Slot Finder<br/>O(n)"]
        GSO["Greedy Schedule Optimizer<br/>O(n log n)"]
    end

    subgraph Data Access Layer
        UserRepo["UserRepository"]
        RoomRepo["RoomRepository"]
        BookRepo["BookingRepository"]
        H2["In-Memory H2 Database<br/>(@Version Optimistic Locking)"]
    end

    UI -->|HTTP Requests| PageCtrl
    UI -->|AJAX Fetch with Bearer JWT| Filter
    Filter -->|Validate Token| JwtUtil
    Filter -->|Populate Context| SecConfig
    
    AuthCtrl --> AuthSvc
    AuthSvc --> UserRepo
    AuthSvc --> JwtUtil
    
    BookingCtrl --> BookingSvc
    BookingSvc --> Algo
    Algo --> BS
    Algo --> NAS
    Algo --> GSO
    
    BookingSvc --> RoomRepo
    BookingSvc --> BookRepo
    
    UserRepo --> H2
    RoomRepo --> H2
    BookRepo --> H2
```

---

### 2. Authentication & Authorization Flow

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Frontend as Web Browser (JS)
    participant AuthCtrl as AuthController
    participant AuthSvc as AuthService / Google
    participant JwtUtil as JwtUtil
    participant JwtFilter as JwtAuthenticationFilter
    participant API as BookingController

    alt Standard Login / Register
        User->>Frontend: Enter Credentials (username / password)
        Frontend->>AuthCtrl: POST /api/auth/login
        AuthCtrl->>AuthSvc: Authenticate User (BCrypt Check)
        AuthSvc->>JwtUtil: Generate JWT Token (claims: sub, role)
        JwtUtil-->>Frontend: Return AuthResponse (JWT Bearer Token)
    else Google OAuth2 Login
        User->>Frontend: Click "Sign in with Google"
        Frontend->>AuthCtrl: POST /api/auth/google (Google ID Token)
        AuthCtrl->>AuthSvc: Verify Google ID Token & Auto-Register User
        AuthSvc->>JwtUtil: Issue Application JWT Token
        JwtUtil-->>Frontend: Return AuthResponse (JWT Bearer Token)
    end

    Frontend->>Frontend: Store Token in localStorage

    note over Frontend, API: Subsequent API Requests
    Frontend->>JwtFilter: Request + Header Authorization: Bearer token
    JwtFilter->>JwtUtil: Validate Token Signature & Expiry
    JwtFilter->>JwtFilter: Set SecurityContext (User + GrantedAuthorities)
    JwtFilter->>API: Forward Request to Endpoint
    API-->>Frontend: Return JSON Response
```

---

### 3. Booking Conflict Detection & Reservation Flow

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Controller as BookingController
    participant Service as BookingService
    participant Repo as BookingRepository
    participant Algo as BookingSchedulerAlgorithm

    Client->>Controller: POST /api/bookings (roomId, title, startTime, endTime)
    Controller->>Service: createBooking(request)
    Service->>Repo: findById(roomId)
    Service->>Repo: findByRoomOrderByStartTimeAsc(room)
    Repo-->>Service: List<Booking> existingIntervals

    Service->>Algo: hasConflict(startTime, endTime, existingIntervals)
    note over Algo: Binary Search for Insertion Index O(log n)<br/>Check Overlap with Neighboring Intervals
    
    alt Overlap Detected
        Algo-->>Service: true (Conflict Exists)
        Service-->>Client: 409 Conflict / BookingConflictException ("Room already booked")
    else No Overlap
        Algo-->>Service: false (Slot Available)
        Service->>Repo: save(new Booking)
        Repo-->>Service: Saved Booking (with @Version ID)
        Service-->>Client: 201 Created (BookingResponse)
    end
```

---

## 🧮 Core Algorithms & Complexity Analysis

The application features a custom, zero-dependency algorithmic engine (`BookingSchedulerAlgorithm`) optimized for schedule management:

| Feature | Algorithmic Strategy | Time Complexity | Space Complexity | Theoretical Basis |
| :--- | :--- | :--- | :--- | :--- |
| **Conflict Detection** | Binary Search on sorted start times + Neighbor Overlap Validation | **$O(\log n)$** | **$O(1)$** | Reduces interval checks from linear scan to logarithmic lower-bound binary search. |
| **Next Available Slot** | Linear Timeline Scan from candidate start time | **$O(n)$** | **$O(1)$** | Iteratively advances candidate window past conflicting reservation end times. |
| **Schedule Optimizer** | Greedy Activity Selection (sorting by earliest end time) | **$O(n \log n)$** | **$O(n)$** | Classic Greedy strategy proving optimal selection for the Interval Scheduling Problem. |

---

## 🛠️ Technology Stack

| Domain | Technology / Library | Version | Description |
| :--- | :--- | :--- | :--- |
| **Language & Runtime** | Java OpenJDK | `21` | Modern Java featuring Virtual Threads, Records, and Pattern Matching. |
| **Framework** | Spring Boot | `3.3.3` | Enterprise application framework with Spring Web & Data JPA. |
| **Security** | Spring Security & JJWT | `6.x` / `0.12.6` | Stateless security architecture, JWT token filter, and BCrypt encoding. |
| **OAuth2** | Spring Security OAuth2 Client | `3.3.3` | Google OAuth2 ID token verification for seamless SSO. |
| **Database** | H2 Database | `In-Memory` | Fast in-memory relational SQL engine with `@Version` optimistic locking. |
| **Templating & UI** | Thymeleaf, HTML5, CSS3, JS | Standard | Server-side routing + Vanilla JS async Fetch frontend with Glassmorphism CSS. |
| **Build System** | Apache Maven | `3.8+` | Project build management and dependency resolution. |
| **Testing** | JUnit 5, MockMvc | `5.x` | Unit, integration, and security controller test suites. |

---

## 📂 Project Directory Structure

```
com.example.meetingscheduler
├── MeetingSchedulerApplication.java      # Application Main Entry Point
├── algorithm
│   ├── BookingInterval.java              # Immutable interval object for algorithm operations
│   └── BookingSchedulerAlgorithm.java    # Core Binary Search & Greedy Activity Selection logic
├── config
│   ├── DataSeeder.java                   # In-memory default admin & employee user seeder
│   └── SecurityConfig.java               # Spring Security 6 stateless filter chain & CORS configuration
├── controller
│   ├── BookingController.java            # REST API endpoints for Rooms, Bookings, & Optimizer
│   ├── ErrorPageController.java          # Custom error page dispatcher
│   └── PageController.java               # Spring MVC view navigation routes
├── dto
│   ├── AvailabilityResponse.java         # Room free/occupied schedule DTO
│   ├── BookingRequest.java               # Booking creation payload
│   ├── BookingResponse.java              # Booking details payload
│   ├── RoomRequest.java                  # Room creation payload
│   ├── RoomResponse.java                 # Room details payload
│   └── ScheduleOptimizationResponse.java # Greedy optimization output DTO
├── entity
│   ├── Booking.java                      # JPA Entity for bookings with @Version optimistic lock
│   └── Room.java                         # JPA Entity for meeting rooms with @Version optimistic lock
├── exception
│   ├── BookingConflictException.java     # Custom exception for schedule overlap
│   └── GlobalExceptionHandler.java       # Centralized REST error handling (@ControllerAdvice)
├── repository
│   ├── BookingRepository.java            # Spring Data JPA Repository for Booking
│   └── RoomRepository.java               # Spring Data JPA Repository for Room
├── security
│   ├── controller
│   │   └── AuthController.java           # Authentication REST Controller (/api/auth/*)
│   ├── dto
│   │   ├── AuthRequest.java              # Username/Password login request DTO
│   │   ├── AuthResponse.java             # Auth token & user info response DTO
│   │   └── GoogleAuthRequest.java        # Google OAuth ID token payload DTO
│   ├── entity
│   │   └── User.java                     # User entity (ROLE_ADMIN, ROLE_EMPLOYEE)
│   ├── filter
│   │   └── JwtAuthenticationFilter.java  # Per-request JWT token parser & security context binder
│   ├── jwt
│   │   └── JwtUtil.java                  # HMAC-SHA256 JWT generator & verifier
│   ├── repository
│   │   └── UserRepository.java           # JPA repository for User accounts
│   └── service
│       ├── AuthService.java              # Registration, Login, & Google SSO Service
│       └── CustomUserDetailsService.java # UserDetails loader for Spring Security
└── service
    └── BookingService.java               # Business logic, validation, & transaction management
```

---

## 📡 API Reference

### 🔐 Authentication & Security (`/api/auth`)

| Method | Endpoint | Access Level | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a new user with `ADMIN` or `EMPLOYEE` role. |
| `POST` | `/api/auth/login` | Public | Authenticate username/password and receive Bearer JWT token. |
| `POST` | `/api/auth/google` | Public | Authenticate via Google OAuth2 ID Token; auto-registers user and returns JWT token. |

### 🏢 Meeting Rooms (`/api/rooms`)

| Method | Endpoint | Access Level | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/rooms` | `ADMIN`, `EMPLOYEE` | Retrieve all active meeting rooms. |
| `POST` | `/api/rooms` | `ADMIN` | Create a new meeting room with name & capacity validation. |
| `DELETE` | `/api/rooms/{id}` | `ADMIN` | Delete a meeting room and all associated reservations. |

### 📅 Bookings & Optimization (`/api`)

| Method | Endpoint | Access Level | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/bookings` | `ADMIN`, `EMPLOYEE` | List bookings (All for `ADMIN`, owned for `EMPLOYEE`). |
| `POST` | `/api/bookings` | `ADMIN`, `EMPLOYEE` | Create a room booking; executes $O(\log n)$ conflict detection. |
| `DELETE` | `/api/bookings/{id}` | `ADMIN`, `EMPLOYEE` | Cancel a booking (`ADMIN` or owner only). |
| `GET` | `/api/rooms/{id}/availability` | `ADMIN`, `EMPLOYEE` | Get occupied and free time slots for a room on a given date (`?date=YYYY-MM-DD`). |
| `GET` | `/api/rooms/{id}/next-slot` | `ADMIN`, `EMPLOYEE` | Find next available free slot (`?start=ISO_DATETIME&durationMinutes=60`). |
| `POST` | `/api/schedule/optimize` | `ADMIN`, `EMPLOYEE` | Execute Greedy Activity Selection on a list of requested meetings. |

---

## 🖥️ Web User Interface & Pages

The application provides a fully responsive UI available at the following URL routes:

| Route | View Template | Description |
| :--- | :--- | :--- |
| `/` | `index.html` | **Dashboard**: System overview, metrics, room list, and quick actions. |
| `/login` | `login.html` | **Authentication Page**: Standard login, registration, & Google OAuth2 SSO button. |
| `/rooms` | `rooms.html` | **Room Management**: View and create meeting rooms. |
| `/bookings` | `bookings.html` | **Bookings Workbench**: Schedule meetings, view timeline, cancel reservations. |
| `/availability` | `availability.html` | **Room Availability Finder**: Visual timeline of free and occupied slots. |
| `/optimizer` | `optimizer.html` | **Schedule Optimizer**: Interactive greedy activity selection simulator. |

---

## 🔑 Demo Credentials

Upon startup, `DataSeeder` automatically populates default demo accounts:

| Username | Password | Role | System Privileges |
| :--- | :--- | :--- | :--- |
| `admin` | `password` | `ROLE_ADMIN` | Full administrative permissions (Create/Delete rooms, delete any booking). |
| `employee` | `password` | `ROLE_EMPLOYEE` | Standard privileges (Book rooms, view availability, cancel own bookings). |

---

## 🧪 Testing & Verification

Execute the complete automated test suite (Unit, Integration, Security, and Algorithmic tests):

```bash
mvn clean test
```

### Key Test Suites:
- **`BookingSchedulerAlgorithmTest`**: Comprehensive algorithmic verification covering Binary Search conflict detection boundary conditions, next slot suggestions, and greedy activity selection.
- **`BookingControllerIntegrationTest`**: End-to-end REST API testing with `MockMvc` and Spring Security authentication contexts.
- **`BookingRepositoryTest`**: JPA persistence, queries, and optimistic locking behavior.
- **`AuthSeedIntegrationTest` / `GoogleAuthTest`**: Authentication logic, BCrypt password matching, and JWT token claims validation.

---

## 💻 How to Run Locally

### Prerequisites
- **Java 21 JDK** or higher
- **Apache Maven 3.8+**

### Execution Steps

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/sunil-singh-030/Meeting-Scheduler.git
   cd Meeting-Scheduler
   ```

2. **Run Tests**:
   ```bash
   mvn clean test
   ```

3. **Start the Application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Access the Application**:
   Open your browser and navigate to:
   [http://localhost:8080](http://localhost:8080)

5. **H2 In-Memory Database Console**:
   Access the database console at: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
   - **JDBC URL**: `jdbc:h2:mem:meetingdb`
   - **User**: `sa`
   - **Password**: *(leave blank)*

---

## 🌐 Google OAuth2 Setup (Optional)

To enable native Google OAuth2 Sign-In:
1. Navigate to [Google Cloud Console](https://console.cloud.google.com/) > **APIs & Services** > **Credentials**.
2. Create an **OAuth 2.0 Client ID** for a Web Application.
3. Add `http://localhost:8080` to **Authorized JavaScript Origins**.
4. In `src/main/resources/templates/login.html`, update the Google Client ID meta attribute with your Client ID.
