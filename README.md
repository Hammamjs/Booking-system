# Booking Platform Backend

A unified booking platform for flights, intercity buses, and event tickets, with hotel reservations and food services
planned as future extensions.

This repository contains the Spring Boot backend. The application follows a Modular Monolith architecture combined with
Clean Architecture, keeping business modules independent while sharing a single deployable application.

University of Bahri, Faculty of Computer Science and Mathematics — Final Year Project.

## 1. Project Overview

The platform aims to provide a centralized booking system with the following goals:

- **Stable pricing**: Providers publish official prices for trips and events, helping prevent price manipulation.
- **Capacity management**: Every trip or event has a fixed capacity. Once all available seats or tickets are booked,
  additional reservations are rejected.
- **Unified booking**: Users can access domestic and international flights, domestic buses, and event tickets through
  one platform.
- **Secure authentication**: Account registration, email verification, login, and token-based authentication.
- **Modular design**: Each business capability is isolated in its own module, making the system easier to maintain and
  extend.

## 2. Technology Stack

| Component                   | Technology                           |
|:----------------------------|:-------------------------------------|
| **Backend**                 | Java, Spring Boot                    |
| **Architecture**            | Modular Monolith, Clean Architecture |
| **Database**                | PostgreSQL                           |
| **Caching**                 | Redis                                |
| **Authentication**          | Spring Security, JWT                 |
| **Password hashing**        | Spring Security `PasswordEncoder`    |
| **Token hashing**           | Custom `TokenHasher` implementation  |
| **Persistence**             | Spring Data JPA, Hibernate           |
| **Email**                   | SMTP                                 |
| **API documentation**       | OpenAPI                              |
| **Testing**                 | JUnit 5, Mockito                     |
| **Web client (planned)**    | Next.js                              |
| **Mobile client (planned)** | Native Android with Kotlin           |

## 3. Architecture

### 3.1 Modular Monolith

The application is deployed as a single Spring Boot application, but its business functionality is divided into
independent modules.
Each module owns its business logic and exposes a public API for communication with other modules.

Current modules:

- `authentication`
- `user`
- `notification`

The modules communicate through their public `api` packages instead of accessing each other's internal implementation or
database repositories directly.

### 3.2 Clean Architecture

Each business module follows this structure:

```text
<module>
├── api              Public contracts exposed to other modules
├── application      Use cases, commands, DTOs, events, and facades
├── domain           Business models, exceptions, and repository interfaces
├── infrastructure   Database, caching, security, and external integrations
└── presentation     REST controllers and HTTP DTOs

```

The dependency direction points inward:

* `presentation` depends on `application`.
* `infrastructure` implements interfaces defined by inner layers.
* `application` coordinates business operations and depends on `domain`.
* `domain` contains business rules and does not depend on Spring, JPA, or infrastructure.

### 3.3 Shared Core

The `core` package contains functionality shared across business modules.

| Package                            | Responsibility                                                                             |
|------------------------------------|--------------------------------------------------------------------------------------------|
| `core.application.port.out`        | Shared outbound ports, such as `CacheRepository`                                           |
| `core.application.usecase`         | Generic `UseCase` interface                                                                |
| `core.domain.exception`            | Application exception hierarchy and error definitions                                      |
| `core.domain.pagination`           | Pagination requests, results, and sorting                                                  |
| `core.infrastructure.cache.redis`  | Redis cache adapter, configuration, and serialization                                      |
| `core.infrastructure.security`     | Application security configuration                                                         |
| `core.infrastructure.web`          | API routes, asynchronous configuration, global exception handling, and HTTP status mapping |
| `core.infrastructure.web.response` | Standard API response structure                                                            |

The shared exception system provides consistent error handling through:

* `AppException`
* `BusinessException`
* `ValidationException`
* `ResourceNotFoundException`
* `CoreError`
* `ErrorCode`
* `ErrorCategory`

`GlobalExceptionHandler` converts application exceptions into standardized HTTP responses.

## 4. Current Project Structure

The following tree represents the current source structure.

```text
src
├── main
│   ├── java/com/app/booking
│   │   ├── BookingApplication.java
│   │   │
│   │   ├── core
│   │   │   ├── application
│   │   │   │   ├── port/out
│   │   │   │   │   └── CacheRepository.java
│   │   │   │   └── usecase
│   │   │   │       └── UseCase.java
│   │   │   │
│   │   │   ├── domain
│   │   │   │   ├── exception
│   │   │   │   └── pagination
│   │   │   │
│   │   │   └── infrastructure
│   │   │       ├── cache/redis
│   │   │       │   ├── adapter
│   │   │       │   ├── config
│   │   │       │   └── serializer
│   │   │       ├── security
│   │   │       └── web
│   │   │           └── response
│   │   │
│   │   └── modules
│   │       │
│   │       ├── authentication
│   │       │   ├── api
│   │       │   ├── application
│   │       │   │   ├── command
│   │       │   │   ├── dto
│   │       │   │   ├── events
│   │       │   │   ├── facade
│   │       │   │   ├── listeners
│   │       │   │   ├── port/out
│   │       │   │   └── usecases
│   │       │   ├── domain
│   │       │   │   ├── exception
│   │       │   │   ├── model
│   │       │   │   └── repository
│   │       │   ├── infrastructure
│   │       │   │   ├── cache
│   │       │   │   ├── persistence
│   │       │   │   │   ├── entity
│   │       │   │   │   ├── mapper
│   │       │   │   │   └── repository
│   │       │   │   └── security
│   │       │   └── presentation
│   │       │       ├── controller
│   │       │       └── dto
│   │       │
│   │       ├── notification
│   │       │   ├── api
│   │       │   ├── application
│   │       │   │   ├── port/out
│   │       │   │   ├── service
│   │       │   │   └── usecases
│   │       │   ├── domain
│   │       │   │   └── model
│   │       │   └── infrastructure
│   │       │       ├── email
│   │       │       └── NotificationApiImpl
│   │       │
│   │       └── user
│   │           ├── api
│   │           │   ├── command
│   │           │   ├── dtos
│   │           │   └── exception
│   │           ├── application
│   │           │   ├── command
│   │           │   ├── facade
│   │           │   └── usecases
│   │           ├── domain
│   │           │   ├── model
│   │           │   └── repository
│   │           ├── infrastructure
│   │           │   ├── api
│   │           │   └── persistence
│   │           │       ├── entity
│   │           │       ├── mapper
│   │           │       └── repository
│   │           └── presentation
│   │               ├── controller
│   │               ├── dto
│   │               └── mapper
│   │
│   └── resources
│       ├── application.properties
│       ├── static
│       │   └── openapi.yaml
│       └── templates
│           └── emails
│               └── activation-email.html
│
└── test
    ├── java/com/app/booking
    │   ├── BookingApplicationTests.java
    │   ├── core
    │   │   └── infrastructure/redis/adapter
    │   │       └── RedisCacheAdapterTest.java
    │   └── modules
    │       ├── authentication
    │       │   └── application/usecases
    │       │       ├── ActivateAccountUseCaseTest.java
    │       │       ├── LoginUseCaseTest.java
    │       │       └── RegistrationUseCaseTest.java
    │       └── user
    │           └── application/usecases
    │               ├── CreateUserTest.java
    │               ├── DeleteUserByIdTest.java
    │               ├── FindAllUsersTest.java
    │               ├── FindUserByEmailTest.java
    │               └── FindUserByIdTest.java
    │
    └── resources
        └── application-test.properties

```

## 5. Implemented Modules

### 5.1 User Module

The user module manages user accounts and provides a public API for other modules.

**Responsibilities:**

* Create users.
* Find users by ID.
* Find users by email.
* Retrieve all users with pagination and sorting.
* Update user information.
* Delete users.
* Manage user roles.
* Manage email verification status.

**Architecture:**

| Layer            | Responsibilities                                                   |
|------------------|--------------------------------------------------------------------|
| `api`            | `UserApi`, `UserResult`, commands, and public exceptions           |
| `application`    | User use cases, commands, and facade                               |
| `domain`         | `User`, `Role`, search criteria, and `UserRepository`              |
| `infrastructure` | JPA entities, mappers, repository implementations, and API adapter |
| `presentation`   | REST controller, request DTOs, and request mapper                  |

Other modules interact with users through `UserApi`, avoiding direct dependencies on the user module's persistence
implementation.

### 5.2 Authentication Module

The authentication module handles account registration, email verification, login, and token management.

**Implemented use cases:**

| Use case                 | Description                                                 |
|--------------------------|-------------------------------------------------------------|
| `RegistrationUseCase`    | Registers a new user and creates authentication credentials |
| `ActivateAccountUseCase` | Verifies a user's email using an activation token           |
| `LoginUseCase`           | Authenticates users and issues access and refresh tokens    |

**Registration flow:**

1. Check whether the email already exists.
2. Create a user through `UserApi`.
3. Hash the user's password.
4. Save the authentication credentials.
5. Generate an activation token.
6. Hash the activation token.
7. Store the hashed token in Redis.
8. Publish `RegistrationCompleteEvent`.
9. Send the activation email through the notification module.

**Account activation flow:**

1. Receive the activation token.
2. Validate that the token is not null or blank.
3. Hash the raw token.
4. Retrieve the associated user ID from Redis.
5. Retrieve the user through `UserApi`.
6. Verify the user's email if it has not already been verified.
7. Delete the activation token from Redis.

**Login flow:**

1. Find the user by email.
2. Verify that the user exists.
3. Check whether the email is verified.
4. Retrieve the user's credentials.
5. Verify the supplied password.
6. Generate a JWT access token.
7. Generate a refresh token.
8. Hash and persist the refresh token.
9. Return the authentication result.

**Security components:**

* `JwtTokenProvider`: Generates JWT access tokens.
* `JwtConfiguration`: Configures JWT infrastructure.
* `JwtProperties`: Holds JWT configuration properties.
* `RefreshTokenGeneratorImpl`: Generates refresh tokens.
* `ActivationTokenGeneratorImpl`: Generates activation tokens.
* `TokenHasherImpl`: Hashes tokens before storage.
* `ActivationTokenStoreImpl`: Stores activation tokens using Redis.
* `PasswordEncoderConfiguration`: Configures password encoding.

### 5.3 Notification Module

The notification module handles communication with users through email.

**Current responsibilities:**

* Provide a public `NotificationApi`.
* Define the `EmailProvider` outbound port.
* Manage email-related domain models.
* Provide email template services.
* Send emails through an SMTP provider.
* Support registration and account activation notifications.

**Architecture:**

| Layer            | Components                                             |
|------------------|--------------------------------------------------------|
| `api`            | `NotificationApi`                                      |
| `application`    | `EmailProvider`, `EmailTemplateService`                |
| `domain`         | `Email`, `Notification`, `NotificationType`            |
| `infrastructure` | SMTP provider, email configuration, API implementation |

The activation email template is located at:

```text
src/main/resources/templates/emails/activation-email.html

```

The authentication module publishes registration events, and `RegistrationEmailListener` handles the notification
workflow.

## 6. Testing

The project uses JUnit 5 and Mockito for unit testing.

**Current test structure:**

| Module         | Test                         | Purpose                                       |
|----------------|------------------------------|-----------------------------------------------|
| Core           | `RedisCacheAdapterTest`      | Tests Redis cache adapter behavior            |
| Authentication | `RegistrationUseCaseTest`    | Tests user registration and token generation  |
| Authentication | `ActivateAccountUseCaseTest` | Tests account activation and token validation |
| Authentication | `LoginUseCaseTest`           | Tests login and authentication scenarios      |
| User           | `CreateUserTest`             | Tests user creation                           |
| User           | `DeleteUserByIdTest`         | Tests user deletion                           |
| User           | `FindAllUsersTest`           | Tests user retrieval with pagination          |
| User           | `FindUserByEmailTest`        | Tests email-based user retrieval              |
| User           | `FindUserByIdTest`           | Tests ID-based user retrieval                 |
| Application    | `BookingApplicationTests`    | Tests application context startup             |

**Testing Approach**

Use case tests focus on business behavior and interactions with dependencies.
For example, authentication tests cover:

* Rejecting registration when an email already exists.
* Hashing passwords before persistence.
* Generating and storing activation tokens.
* Rejecting invalid or expired activation tokens.
* Activating unverified accounts.
* Avoiding unnecessary activation for already verified accounts.
* Rejecting login attempts with unverified emails.
* Rejecting invalid credentials.

Run the tests using:

```bash
./mvnw test

```

Or, if Maven is installed globally:

```bash
mvn test

```

## 7. API Documentation

The API documentation is maintained using OpenAPI.

**Location:**

```text
src/main/resources/static/openapi.yaml

```

New endpoints should be documented in the OpenAPI specification, including:

* Endpoint paths and HTTP methods.
* Request parameters and bodies.
* Response structures.
* HTTP status codes.
* Authentication requirements.
* Error responses.

## 8. Future Development Roadmap

The following modules are planned extensions of the current platform.

| Module      | Purpose                                              | Dependencies         |
|-------------|------------------------------------------------------|----------------------|
| `providers` | Airlines, bus companies, and event organizers        | User                 |
| `travel`    | Flights, buses, trip details, prices, and capacities | Providers            |
| `events`    | Events, ticket categories, and individual seats      | Providers            |
| `bookings`  | Reservations, trip bookings, and event tickets       | User, Travel, Events |
| `payments`  | Payment processing and booking confirmation          | Bookings             |
| `food`      | Restaurant menus and food orders                     | Providers, Bookings  |
| `hotels`    | Hotels, rooms, and hotel reservations                | Providers, Bookings  |

### 8.1 Database Improvements

Planned improvements include:

* PostgreSQL database migrations using Flyway.
* Clear ownership of database tables by modules.
* Transactional booking operations.
* Atomic capacity updates to prevent overbooking.
* Unique constraints for event seats.
* Temporary booking holds with expiration during payment processing.

### 8.2 Quality and Reliability

Future testing improvements:

* Integration tests using Testcontainers.
* PostgreSQL integration testing.
* REST API integration tests.
* Authentication and authorization tests.
* Booking concurrency tests.
* CI/CD pipelines to automatically run tests before merging changes.

### 8.3 Client Applications

**Web application**

* Next.js.
* Responsive user interface.
* SEO-friendly public pages.
* User booking dashboard.

**Mobile application**

* Native Android.
* Kotlin.
* Pre-release MVP.

## 9. Development Guidelines

When implementing a new module, follow these conventions:

1. Use the standard module structure: `api`, `application`, `domain`, `infrastructure`, and `presentation`.
2. Keep domain logic independent of Spring and JPA.
3. Implement business operations as application use cases using the shared `UseCase` interface.
4. Define repository interfaces in the domain layer.
5. Implement repositories in the infrastructure layer.
6. Expose public module contracts through the `api` package.
7. Communicate with other modules through their public APIs.
8. Never access another module's internal repositories or database entities directly.
9. Use the shared exception hierarchy for consistent error handling.
10. Write unit tests for use cases and integration tests for infrastructure components.
11. Document new endpoints in the OpenAPI specification.

## 10. Project Status

| Area                            | Status      |
|---------------------------------|-------------|
| Modular monolith architecture   | Implemented |
| Shared core infrastructure      | Implemented |
| Redis cache integration         | Implemented |
| User management                 | Implemented |
| User persistence                | Implemented |
| Authentication and registration | Implemented |
| Email verification              | Implemented |
| JWT access token generation     | Implemented |
| Refresh token persistence       | Implemented |
| SMTP email notifications        | Implemented |
| Unit testing                    | In progress |
| OpenAPI documentation           | In progress |
| Provider management             | Planned     |
| Flights and buses               | Planned     |
| Events and ticketing            | Planned     |
| Booking management              | Planned     |
| Payment integration             | Planned     |
| Hotel and food services         | Planned     |

## 11. Repository

This repository contains the Spring Boot backend of the Booking Platform.

The web and Android applications are planned client applications that will communicate with the backend through its REST
API.