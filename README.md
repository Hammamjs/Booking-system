# Booking Platform Backend

A unified platform for booking **flights**, **intercity buses** and **event tickets**, with hotel reservation and food
service planned as extensions.

This repository holds the **Spring Boot backend**. It is built as a **modular monolith**: one deployable application,
split into feature modules, where every module follows **Clean Architecture**.

> University of Bahri, Faculty of Computer Science and Mathematics, final year project.

---

## 1. What the project solves

- **Stable prices.** Providers publish one official price per trip or event, which limits price manipulation.
- **No overcrowding.** Every trip or event has a fixed capacity. Once it is full, no more reservations are accepted,
  which also reduces the spread of disease in crowded places.
- **One place to book.** Flights (domestic and international), buses (domestic) and event seats in a single system.

## 2. Tech stack

| Part              | Technology                                       |
|-------------------|--------------------------------------------------|
| Backend           | Spring Boot (this repository)                    |
| Database          | PostgreSQL                                       |
| Web (planned)     | Next.js                                          |
| Mobile (planned)  | Native Android with Kotlin, as a pre-release MVP |
| API documentation | OpenAPI (`static/openapi.yaml`)                  |

## 3. Architecture

### 3.1 Modular monolith

One application, one database. Each feature lives in its own module under `modules/`, and a module only talks to another
module through that module's **api** package, never through its tables or internal classes.

### 3.2 Clean Architecture inside each module

```
<module>
├── api              public contract other modules may use
├── application      use cases, commands, facades (depends on domain)
├── domain           models, business rules, exceptions, repository interfaces (depends on nothing)
├── infrastructure   JPA entities, mappers, repository implementations
└── presentation     controllers, request DTOs, request mappers
```

Dependencies point inward: `presentation` and `infrastructure` depend on `application`, `application` depends on
`domain`, and `domain` depends on nothing.

### 3.3 The `core` package

Shared code that every module can use:

| Package                   | Contents                                                                                             |
|---------------------------|------------------------------------------------------------------------------------------------------|
| `core.exceptions`         | `AppException`, `BusinessException`, `ValidationException`, `ResourceNotFoundException`, `ErrorCode` |
| `core.infrastructure.web` | `GlobalExceptionHandler`, `SecurityConfiguration`                                                    |
| `core.usecase`            | `UseCase`, the base interface for use cases                                                          |

## 4. Current project structure

```
./src
├── main
│   ├── java
│   │   └── com
│   │       └── app
│   │           └── booking
│   │               ├── BookingApplication.java
│   │               ├── core
│   │               │   ├── exceptions
│   │               │   │   ├── AppException.java
│   │               │   │   ├── BusinessException.java
│   │               │   │   ├── ErrorCode.java
│   │               │   │   ├── ResourceNotFoundException.java
│   │               │   │   └── ValidationException.java
│   │               │   ├── infrastructure
│   │               │   │   └── web
│   │               │   │       ├── GlobalExceptionHandler.java
│   │               │   │       └── SecurityConfig.java
│   │               │   └── usecase
│   │               │       └── UseCase.java
│   │               └── modules
│   │                   ├── authenticationModule
│   │                   │   ├── application
│   │                   │   │   ├── command
│   │                   │   │   ├── facade
│   │                   │   │   └── usecases
│   │                   │   ├── autenticationModuleApi
│   │                   │   ├── domain
│   │                   │   ├── infrastructure
│   │                   │   └── presentation
│   │                   └── userModule
│   │                       ├── api
│   │                       │   └── UserModuleApi.java
│   │                       ├── application
│   │                       │   ├── command
│   │                       │   │   ├── CreateUserCommand.java
│   │                       │   │   └── UserResult.java
│   │                       │   ├── facade
│   │                       │   │   └── UserFacade.java
│   │                       │   ├── services
│   │                       │   │   └── UserModuleApiImpl.java
│   │                       │   └── useCases
│   │                       │       ├── CreateUserUseCase.java
│   │                       │       ├── DeleteUserByIdUseCase.java
│   │                       │       ├── FindAllUsersUseCase.java
│   │                       │       ├── FindByIdUseCase.java
│   │                       │       └── FindUserByEmailUseCase.java
│   │                       ├── domain
│   │                       │   ├── exception
│   │                       │   │   ├── EmailAlreadyExistException.java
│   │                       │   │   └── UserNotFoundException.java
│   │                       │   ├── model
│   │                       │   │   ├── objectValues
│   │                       │   │   ├── Role.java
│   │                       │   │   └── User.java
│   │                       │   └── repository
│   │                       │       └── UserRepository.java
│   │                       ├── infrastructure
│   │                       │   └── persistence
│   │                       │       ├── entity
│   │                       │       │   └── UserJpaEntity.java
│   │                       │       ├── mapper
│   │                       │       │   └── UserMapper.java
│   │                       │       └── repository
│   │                       │           ├── UserJpaRepository.java
│   │                       │           └── UserRepositoryImpl.java
│   │                       └── presentation
│   │                           ├── controller
│   │                           │   └── UserController.java
│   │                           ├── dto
│   │                           │   ├── CreateUserRequest.java
│   │                           │   └── GetByIdRequest.java
│   │                           └── mapper
│   │                               └── UserRequestMapper.java
│   └── resources
│       ├── application.properties
│       └── static
│           └── openapi.yaml
└── test
    ├── java
    │   └── com
    │       └── app
    │           └── booking
    │               ├── BookingApplicationTests.java
    │               └── modules
    │                   └── userModule
    │                       └── application
    │                           └── usecases
    │                               ├── CreateUserTest.java
    │                               ├── DeleteUserByIdTest.java
    │                               ├── FindAllUsersTest.java
    │                               └── FindUserByEmailTest.java
    └── resources
        └── test-application.properties
```

## 5. What the project contains now

| Area                    | Status               | Details                                                                                                          |
|-------------------------|----------------------|------------------------------------------------------------------------------------------------------------------|
| Application entry point | Done                 | `BookingApplication`                                                                                             |
| Shared core             | Done                 | Exception hierarchy with `ErrorCode`, global exception handler, security configuration, `UseCase` base interface |
| `user`                  | Done (first version) | Full Clean Architecture layout, see below                                                                        |
| `authentication`        | Scaffolded           | Folders for all layers exist, but there are no classes yet                                                       |
| API documentation       | Started              | `openapi.yaml` under `static`                                                                                    |
| Tests                   | Started              | Context test, plus use case tests for `user`                                                                     |

### The `user` (reference module)

This is the module to copy when building a new one.

| Layer            | Contents                                                                                                                               |
|------------------|----------------------------------------------------------------------------------------------------------------------------------------|
| `api`            | `UserApi`, the contract other modules use. Implemented by `UserApiImpl` in `application/services`                                      |
| `application`    | `CreateUserCommand`, `UserResult`, `UserFacade`, and five use cases: create, delete by id, find all, find by id, find by email         |
| `domain`         | `User` and `Role` models, `UserRepository` interface, `EmailAlreadyExistException` and `UserNotFoundException`                         |
| `infrastructure` | `UserJpaEntity`, `UserMapper`, `CredentialJpaRepository` (Spring Data) and `UserRepositoryImpl`, which implements the domain interface |
| `presentation`   | `UserController`, `CreateUserRequest`, `GetByIdRequest`, `UserRequestMapper`                                                           |

### Tests

- `BookingApplicationTests` checks that the application context starts.
- Unit tests exist for the create, delete by id, find all and find by email use cases.
- `application-test.properties` holds the test configuration.

## 6. What will be added

### 6.1 Modules

| Module                 | Purpose                                                                       | Depends on            |
|------------------------|-------------------------------------------------------------------------------|-----------------------|
| `authentication`       | Login and token handling, using `user` through its api                        | users                 |
| `providersModule`      | Airlines, bus companies and event organizers, with verification               | none                  |
| `travelModule`         | Flights and buses: trips, flight and bus details, capacity and price          | providers             |
| `eventsModule`         | Events and individual seats                                                   | providers             |
| `bookingsModule`       | Every reservation: bookings, trip bookings and event tickets                  | users, travel, events |
| `paymentsModule`       | Payment for a booking, which confirms it                                      | bookings              |
| `foodModule` (later)   | Menu items and food orders, optionally linked to a booking                    | providers, bookings   |
| `hotelsModule` (later) | Hotels, rooms and hotel bookings, plugged into the same bookings and payments | providers, bookings   |

### 6.2 Database

- One PostgreSQL database with **one schema**, grouped by module.
- Versioned migrations per feature (for example Flyway).
- Booking safety: an atomic update on `available_tickets` for trips, a unique constraint on each event seat, and a
  hold-with-expiry while a user is paying.

### 6.3 Quality

- Use case tests for every module, plus integration tests against a real PostgreSQL database.
- API tests for controllers, and a concurrency test where two users book the last seat and only one succeeds.
- Automated checks on the repository so tests run before changes are merged.

### 6.4 Clients

- **Web:** Next.js application, for SEO and dynamic routing.
- **Mobile:** native Android application in Kotlin, as a pre-release MVP.

## 7. Rules for building a new module

1. Copy the layout of `user`: `api`, `application`, `domain`, `infrastructure`, `presentation`.
2. Keep `domain` free of Spring and JPA code.
3. Put a use case in `application` for each action, implementing `UseCase`.
4. Define the repository as an **interface in `domain`** and implement it in `infrastructure`.
5. Expose only what other modules need through the module's `api`. Never read another module's tables or use its
   internal classes.
6. Throw exceptions from `core.exceptions` so `GlobalExceptionHandler` returns consistent errors.
7. Add use case tests next to the module, and document new endpoints in `openapi.yaml`.

## 9. Source code

All project code lives in this GitHub repository: backend, web application and Android application.
