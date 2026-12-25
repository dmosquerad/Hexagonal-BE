# Hexagonal Architecture - Java Project

This is an example project implementing **hexagonal architecture** (ports and adapters pattern) using **Java** and **Spring Boot**.

## 📋 Description

This repository is a practical implementation of **Hexagonal Architecture (Ports & Adapters)** in a **multi-module Maven** setup.

The goal is to keep the business core isolated from frameworks and infrastructure concerns, making the codebase easier to evolve, test, and maintain over time.

It is organized around these main Maven modules:

- **Domain**: business model, core rules, and ports, framework-agnostic
- **Application**: use cases and services that orchestrate the domain
- **Infrastructure**: inbound adapters (REST, Kafka, schedulers), outbound adapters (PostgreSQL, MongoDB, Redis datastore, RabbitMQ, configuration), and the Outbox/Inbox processing components
- **Contract**: OpenAPI and AsyncAPI contracts for external HTTP and messaging integrations
- **Boot**: Spring Boot composition root and runtime wiring

Shared test fixtures are provided by the `domain` and `application` test JARs; there is no separate `test-kit` Maven module.

The API follows a **contract-first** approach with OpenAPI. The project also demonstrates synchronous and asynchronous idempotency backed by Redis, and includes unit, integration, architecture, and E2E tests.

### Tech Stack

- **Java 25**, **Spring Boot 4.2.1**, and **Maven 3.9.15** (multi-module build)
- **PostgreSQL** (user data), **MongoDB** (Outbox/Inbox events), **Redis** (key-value storage for Spring Cache and ShedLock)
- **RabbitMQ** (user events published through Spring Cloud Stream) and **Apache Kafka** (user events consumed through Spring Cloud Stream)
- **Redis-backed idempotency** for synchronous result replay and asynchronous request tracking
- **MapStruct** and **Lombok** for mapping and boilerplate
- **springdoc-openapi** for API documentation
- **ArchUnit** for architecture tests, **JaCoCo** for coverage, **Spotless** (google-java-format) for formatting, and **Karate** for E2E tests

## 🏗️ Project Structure

The project is organized as a multi-module Maven workspace with deployment resources:

```
Hexagonal-BE/
├── code/                                    # Maven multi-module workspace
│   ├── pom.xml                              # Parent POM (dependency management, plugins, profiles)
│   ├── contract/                            # External and bus contracts
│   │   ├── inbound/
│   │   │   ├── endpoint/rest/               # OpenAPI server stubs (user-rest-server, email-rest-server)
│   │   │   └── messaging/kafka/             # AsyncAPI consumer contract for user events
│   │   └── outbound/
│   │       └── event/rabbitmq/              # AsyncAPI event payloads and bindings
│   ├── domain/                              # Framework-agnostic domain model and outbound ports
│   │   └── src/main/java/.../domain/
│   │       ├── annotation/                  # Application component stereotypes
│   │       ├── model/aggregate, entity/      # Domain types (User, Inbox, Outbox, Order, OrderLine)
│   │       ├── model/criteria, vo/           # Repository criteria and value objects, including idempotency
│   │       ├── model/event/                  # User domain events
│   │       ├── port/out/                    # Repository, configuration, transaction, idempotency, Inbox/Outbox and event-publisher ports
│   │       ├── service/                     # Domain services (EmailBlockPolicy)
│   │       └── exception/                   # Domain exceptions
│   ├── application/                         # Use cases and application services
│   │   └── src/main/java/.../application/
│   │       ├── port/in/                     # CommandBus and QueryBus functional contracts
│   │       ├── usecase/                     # *UseCaseImpl classes in feature-specific impl/ packages
│   │       └── service/                     # *ServiceImpl classes in feature-specific impl/ packages
│   ├── infrastructure/
│   │   ├── bus/                             # Cross-cutting handler execution aspects and decorators
│   │   ├── inbound/
│   │   │   ├── endpoint/rest/               # REST controllers/adapters in impl/ packages, DTO mappers, exception handling
│   │   │   ├── job/scheduled/               # Inbox and Outbox polling schedulers
│   │   │   └── messaging/kafka/             # Kafka stream functions, consumer implementations and mappers
│   │   ├── inbox/                           # Inbox persistence and processing service
│   │   ├── outbox/                          # Outbox processing service and message mappers
│   │   ├── outbound/
│   │   │   ├── configuration/               # Configuration adapters (email block rules, scheduler policies)
│   │   │   ├── database/
│   │   │   │   ├── postgresql/              # User persistence (JPA / PostgreSQL)
│   │   │   │   └── mongodb/                 # Outbox and Inbox event storage (MongoDB)
│   │   │   │   ├── redis/                   # Redis datastore, Spring Cache, idempotency and scheduler locks
│   │   │   └── event/rabbitmq/              # RabbitMQ publisher adapter (Spring Cloud Stream)
│   │   └── transaction/                     # Read/write transaction boundaries
│   └── boot/                                # Spring Boot composition root and runtime configuration
├── e2e/
│   └── karate/                              # End-to-end API tests (Karate)
└── deployment/
    └── docker/                              # Docker Compose and init scripts (PostgreSQL, MongoDB, Redis, RabbitMQ, Kafka)
```

Each Maven module uses `src/main/java` for production code and `src/test/java` for tests, organized into `unit`, `integration`, `architecture`, and `databuilder` directories. Integration tests use the `*TestIT` naming convention and run with the `integration-tests` profile. The `CommandBus` and `QueryBus` input contracts live in the Application module, not in a separate Contract module.

## 🔄 Module Communication

```mermaid
flowchart TB
    subgraph BOOT["Boot"]
        direction TB
        BOOT_APP["Composition root"]
    end

    subgraph INBOUND["Inbound"]
        direction LR
        subgraph ENTRY["Entry points"]
            direction LR
            REST["REST / OpenAPI"]
            KAFKA["Kafka"]
            SCHED["Scheduler"]
        end
        INBOUND_ADAPTERS["Inbound adapters"]
    end

    subgraph APP["Application"]
        direction LR
        UC["Use cases"]
        SERVICES["Services"]
    end

    subgraph DOMAIN["Domain"]
        direction LR
        MODEL["Models"]
        PORTS["Ports"]
    end

    subgraph OUTBOUND["Outbound"]
        direction LR
        subgraph OUTBOUND_ADAPTERS["Adapters"]
            direction TB
            subgraph DATABASE_ADAPTERS["Database"]
                direction LR
                DATABASE_ADAPTER["PostgreSQL"]
                MONGO_ADAPTERS["MongoDB"]
            end
            subgraph REDIS_CACHE_ADAPTERS["Cache"]
                direction LR
                REDIS_CACHE["Redis"]
            end
            CONFIG["Configuration"]
            REDIS_LOCK_ADAPTER["Redis lock"]
            EVENT["RabbitMQ publisher"]
        end
        subgraph EXTERNAL_CONNECTORS["Connections"]
            direction LR
            POSTGRES_CONNECTION["PostgreSQL"]
            MONGO_CONNECTION["MongoDB"]
            REDIS_CONNECTION["Redis"]
            PRODUCER["RabbitMQ sender<br/>Circuit breaker"]
        end
    end

    subgraph RUNTIME_INFRASTRUCTURE["Runtime"]
        direction LR
        subgraph PROCESSING["Processing"]
            direction LR
            INBOX["Inbox"]
            OUTBOX["Outbox"]
        end
        subgraph CROSS_CUTTING["Shared"]
            direction LR
            TX["Transactions"]
            CACHE["Redis caches<br/>Spring Cache · Hibernate L2 (Redisson)"]
        end
    end

    subgraph SYSTEMS["External systems"]
        direction LR
        CLIENT([HTTP client])
        KAFKA_BROKER([Kafka])
        POSTGRES[(PostgreSQL)]
        MONGO[(MongoDB)]
        REDIS[(Redis)]
        RABBIT[(RabbitMQ)]
        CONFIG_FILE[(application-configuration.yml)]
    end

    CLIENT --> REST
    KAFKA_BROKER --> KAFKA
    REST --> INBOUND_ADAPTERS
    KAFKA --> INBOUND_ADAPTERS
    SCHED --> INBOUND_ADAPTERS
    SCHED --> PORTS
    INBOUND_ADAPTERS --> UC
    UC --> PORTS
    PORTS --> INBOX
    PORTS --> OUTBOX
    INBOX --> UC
    OUTBOX --> EVENT
    UC --> SERVICES
    UC -. "transaction" .-> PORTS
    SERVICES --> MODEL
    SERVICES --> PORTS
    PORTS --> DATABASE_ADAPTER
    PORTS --> REDIS_CACHE
    REDIS_CACHE --> MONGO_ADAPTERS
    REDIS_CACHE -. "cache" .-> CACHE
    PORTS --> REDIS_LOCK_ADAPTER
    PORTS --> CONFIG
    CONFIG_FILE --> CONFIG
    PORTS --> TX
    REDIS_LOCK_ADAPTER --> REDIS_CONNECTION
    DATABASE_ADAPTER --> CACHE
    CACHE --> REDIS_CONNECTION
    PORTS --> EVENT
    EVENT --> PRODUCER
    DATABASE_ADAPTER --> POSTGRES_CONNECTION
    MONGO_ADAPTERS --> MONGO_CONNECTION
    POSTGRES_CONNECTION --> POSTGRES
    MONGO_CONNECTION --> MONGO
    REDIS_CONNECTION --> REDIS
    PRODUCER --> RABBIT
    EVENT -. "failure: retry" .-> PORTS

    BOOT_APP -. "wires" .-> INBOUND
    BOOT_APP -.-> APP
    BOOT_APP -.-> OUTBOUND
    BOOT_APP -.-> RUNTIME_INFRASTRUCTURE

    classDef external fill:#f1f5f9,stroke:#64748b,color:#0f172a
    classDef inbound fill:#dbeafe,stroke:#3b82f6,color:#172554
    classDef application fill:#dcfce7,stroke:#22c55e,color:#14532d
    classDef domain fill:#ede9fe,stroke:#8b5cf6,color:#312e81
    classDef infrastructure fill:#ffedd5,stroke:#f97316,color:#7c2d12
    classDef boot fill:#e2e8f0,stroke:#475569,color:#0f172a
    class CLIENT,KAFKA_BROKER,POSTGRES,MONGO,REDIS,RABBIT external
    class REST,KAFKA,SCHED inbound
    class INBOUND_ADAPTERS inbound
    class UC,SERVICES application
    class MODEL,PORTS domain
    class INBOX,OUTBOX,DATABASE_ADAPTER,MONGO_ADAPTERS,REDIS_CACHE,CONFIG,REDIS_LOCK_ADAPTER,EVENT,PRODUCER,POSTGRES_CONNECTION,MONGO_CONNECTION,REDIS_CONNECTION,TX,CACHE infrastructure
    class BOOT_APP boot
```

Read top to bottom: entry points → inbound adapters → application → domain ports → infrastructure adapters → external systems. Solid arrows show runtime calls or data flow; dashed arrows show cache lookup/eviction, transaction boundaries, or Boot wiring. Inbound adapters translate incoming requests and events into calls to application use cases. `CommandBus` and `QueryBus` are functional contracts extended by use cases, not central dispatchers. User events reach RabbitMQ after transaction commit; failed sends are stored in MongoDB Outbox for scheduled retry.

## 🚀 Quick Start

### Prerequisites
- **JDK 25**
- **Maven 3.9.15**
- **Docker** with Docker Compose

### 1. Start infrastructure
```bash
docker compose -f deployment/docker/docker-compose.yml up -d
```

This starts **PostgreSQL** (port 5432), **MongoDB** (port 27017), **Redis** (port 6379), **RabbitMQ** (ports 5672 / 15672), **Kafka** (port 9092), and Kafka UI (port 8090). The `kafka-init` service creates the `user` topic (3 partitions). PostgreSQL schema, seed data, indexes, and functions are loaded from `deployment/docker/postgres/`, and MongoDB initialization runs from `deployment/docker/mongo/`.

### 2. Build & Run
```bash
cd code
mvn clean install
cd boot
mvn spring-boot:run
```

Application available at: **http://localhost:8080/api**

## 📚 Modules

### Domain
Framework-agnostic module containing the core business model and its outbound ports. It has no Spring dependency. Input contracts (`CommandBus` and `QueryBus`) are owned by the Application module in `application.port.in`.

**Content:**
- Entities (`User`, `Inbox`, `Outbox`, `OrderLine`) and aggregates (`Order`, `AggregateRoot`)
- Email value objects (`EmailVo`, `EmailBlockRulesVo`) with factories and predicates
- Idempotency models and ports for synchronous and asynchronous request handling
- Scheduler configuration value objects for Outbox and Inbox
- Criteria for repository queries, such as user email and Outbox status/aggregate
- Ports Out: user, Inbox, Outbox and idempotency repositories; configuration; transaction boundaries; Inbox/Outbox processing; typed event publishers
- Domain exceptions (`DomainException`, `InvalidValueException`, `ResourceNotFoundException`)

### Application
Orchestrates the domain through use cases and services. Use cases implement the application input contracts and depend on domain outbound ports through application services.

**Content:**
- Use cases for User CRUD (create, get all, find by id, exists, update, patch, delete) and email block-rules retrieval
- Use cases for Outbox retry and Inbox persist/retry
- Synchronous idempotency with completed-result replay, and asynchronous idempotency request processing
- Use case classes implement the typed `CommandBus` or `QueryBus` contract directly; they are named `*UseCaseImpl` and live in feature-specific `impl` packages
- Application services for user, email, inbox, and outbox are named `*ServiceImpl` and live in `impl` packages

### Infrastructure
Adapters that connect application use cases and domain ports to external technologies. Each concern is a separate Maven module.

### Contract

Contracts are grouped by their consumer/direction under `code/contract`, independently of adapter implementations.

#### Inbound — REST (`code/contract/inbound/endpoint/rest`)
Holds the OpenAPI specifications and generates server-side stubs consumed by the inbound controllers.

**Content:**
- `contract-inbound-user-rest-server`: OpenAPI spec for the User API
- `contract-inbound-email-rest-server`: OpenAPI spec for the Email rules API
- Generated Java interfaces implemented by REST controllers

#### Inbound — Kafka (`code/contract/inbound/messaging/kafka`)
The AsyncAPI specification defines the user events consumed from Kafka. During `generate-sources`, the evryfs AsyncAPI Maven plugin generates Java payload models and consumer contract interfaces. `UserKafkaStreamConfig` exposes separate Spring Cloud Stream `Consumer<Message<...>>` functions for create, update and delete events; each forwards the generated payload and message metadata to `UserKafkaConsumerImpl`. The consumer delegates to the concrete `UserKafkaConsumerAdapterImpl`, which maps the message and invokes the corresponding `*UseCaseImpl`. If processing throws, the adapter persists the message through `PersistInboxUseCaseImpl` so the scheduled Inbox processor can retry it. Bindings are configured in `application-messaging-kafka.yml`. No JavaScript generator is required.


#### Outbound — RabbitMQ (`code/contract/outbound/event/rabbitmq`)
The AsyncAPI specification defines user event payloads and `send` operations. During `generate-sources`, the evryfs AsyncAPI Maven plugin generates the Java payload models. RabbitMQ adapters handle domain events and, after commit, delegate to the circuit-breaking sender using Spring Cloud Stream's Rabbit binder and `StreamBridge`; broker bindings and the Outbox fallback remain configured in the application.

The evryfs plugin supports local external references in AsyncAPI documents. AsyncAPI generation is part of Maven's `generate-sources` phase and requires no Node.js or npm.

#### Handler Execution (`code/infrastructure/bus`)
Provides cross-cutting execution behavior for application use-case handlers.

**Content:**
- Aspect-based handler execution interception
- Execution context and decorators, including logging
- Use cases are injected directly by inbound adapters; this module does not implement a command/query dispatcher

#### Inbound — Scheduled Jobs (`code/infrastructure/inbound/job/scheduled`)
Manages scheduled tasks that poll and process persisted events.

**Components:**
- **Outbox**: polls pending Outbox events with configurable retry policies
- **Inbox**: polls pending Inbox records and dispatches them to the application
- `InboxSchedulerImpl` and `OutboxSchedulerImpl` configure Spring scheduling and delegate to the concrete `InboxSchedulerAdapterImpl` and `OutboxSchedulerAdapterImpl`, which invoke the retry use cases

#### Inbound — REST (`code/infrastructure/inbound/endpoint/rest`)
Exposes the HTTP API. Controllers implement the generated OpenAPI interfaces and delegate to concrete `UserControllerAdapterImpl` or `EmailControllerAdapterImpl` classes in `impl` packages. The adapters translate requests into application commands and queries without redundant internal adapter interfaces.

**Content:**
- REST controllers implementing the generated OpenAPI interfaces
- MapStruct DTO mappers, one per operation (e.g. `CreateUserCommandDtoMapper`, `UserReadDtoMapper`, `EmailBlockRulesDtoMapper`)
- Centralized REST exception handling

Each user and email endpoint has an independent, per-instance rate limit of 60 controller
invocations per minute and a semaphore bulkhead of 20 concurrent invocations. These limits
are shared by clients of the same endpoint, not across application instances; rejected calls
return HTTP 429 or 503, respectively. The controller annotations select the shared `rest`
configuration, whose numerical limits are configured in
`code/infrastructure/inbound/endpoint/rest/src/main/resources/application-restserver.yml`.

#### Outbound — Database (`code/infrastructure/outbound/database`)
Implements persistence with PostgreSQL and MongoDB through modular adapters.

**Modules:**
- **PostgreSQL** (`postgresql/`): User data persistence with Spring Data JPA
  - Repository adapters implementing Ports Out
  - MapStruct mappers: `UserFromPostgresqlMapper`, `UserToPostgresqlMapper`
  - Hibernate second-level entity cache for `UserDao` and query cache for `findByUserId`, backed by Redis through Redisson

- **MongoDB** (`mongodb/`): Outbox and Inbox event storage for reliable message publishing
  - Outbox and Inbox event repositories (read/write)
  - MapStruct mappers: `OutboxDaoMapper`, `OutboxDoFromMongodbMapper`
  - Outbox configuration

**Content:**
- Data access abstractions for domain persistence
- Database-specific adapters and configurations

#### Outbound — Redis Database (`code/infrastructure/outbound/database/redis`)
Provides Redis for Spring Cache, MongoDB Inbox/Outbox read-through caching, synchronous and asynchronous idempotency storage, and ShedLock-based distributed scheduler locks under the `lock/` package. Idempotency processing and completed-result TTLs are configurable in `application-configuration.yml`. Synchronous idempotency stores the request body and its fingerprint in the value, keyed by idempotency key, HTTP method and path; reusing that combination with a different body returns HTTP 422 until the entry expires. Request bodies may contain sensitive data, so protect Redis access and persistence accordingly. This key format differs from the previous one: old entries cannot be replayed by the new version, and old and new instances do not share reservations. Plan deployment around the previous entries' TTLs to avoid duplicate execution. Separate primary Redis read and write adapters implement the Inbox/Outbox ports. The read adapters convert cached `InboxDao`/`OutboxDao` results into domain objects; their cache repositories load MongoDB on a miss and store DAO lists using Java serialization. Values in the dynamic `aggregateId` and `payload.data` fields, including nested values, must be serializable. The Inbox and Outbox caches use new namespaces to avoid reading entries in the previous format; during a rolling upgrade, old and new application versions do not share cache invalidations. Write adapters delegate to write cache repositories, which call MongoDB and evict the matching read cache after a successful operation. The module also owns the shared `redisson.yaml` connection configuration. Hibernate's second-level cache for `UserDao` remains configured in the PostgreSQL module and uses Redisson as its Hibernate cache provider. PostgreSQL integration tests generate a temporary Redisson configuration for the Redis Testcontainer and register its path through Spring's dynamic properties. Schedulers provide the lock name and duration through the shared lock port; Inbox and Outbox lock durations are configured independently under `scheduler.inbox.lock-at-most-for` and `scheduler.outbox.lock-at-most-for` in `application-configuration.yml`.

The synchronous Redis key is `<idempotency-key>:<method>:<path>`; the asynchronous key is `<idempotency-key>`. Both formats omit the previous prefixes, so existing synchronous and asynchronous reservations are not visible after deployment. UUID-only asynchronous keys share Redis's global namespace with other applications; avoid using conflicting keys.

#### Outbox (`code/infrastructure/outbox`)
Publishes persisted outbox events to external messaging systems.

**Modules:**
- Outbox processing service (`OutboxProcessService`) and message serialization/routing
- `OutboxProcessService` maps persisted Outbox records to user event payloads and raises Spring application events
- RabbitMQ adapters handle those events after commit and delegate to the sender using Spring Cloud Stream / `StreamBridge`
- Failed broker sends are persisted to MongoDB Outbox for retry by the scheduled Outbox worker
- The current fallback is not a transactional outbox: the user transaction commits before a
  failed send is written to MongoDB, and an outbox retry can be marked processed before its
  after-commit send runs. A crash or persistence failure can therefore lose an event.
- The RabbitMQ sender uses a local circuit breaker shared by user-event bindings. It opens at 50%
  failures over 10 calls, waits 30 seconds, then permits 3 trial calls. The sender returns `false`
  for a rejected or failed send so the adapter follows the existing Outbox path. These thresholds
  are configured in `application-rabbitmq.yml`.
  A successful `StreamBridge.send` result does not itself guarantee broker confirmation.
- RabbitMQ payloads and bindings are defined by the outbound AsyncAPI contract

**Content:**
- Outbox processing adapter and message serialization/routing
- Scheduled outbox polling and publishing

#### Inbox (`code/infrastructure/inbox` and `code/infrastructure/inbound/messaging/kafka`)
Persists Kafka messages that could not be applied immediately, then processes them asynchronously.

- Kafka uses its own message DTOs with a `messageHeader` and nested `data`; these are not RabbitMQ contract classes.
- MongoDB deduplicates by the unique `(messageId, messageDate)` key.
- The Kafka consumer first attempts the corresponding user use-case implementation; on failure, it registers the message through `PersistInboxUseCaseImpl`.
- The scheduled worker claims `PENDING` records, dispatches user commands, retries failures, and marks exhausted records `FAILED`.


#### Outbound — Configuration (`code/infrastructure/outbound/configuration`)
Provides runtime configuration values imported by the Boot application, including email block rules, idempotency TTLs, and scheduler policies.

**Content:**
- Repository adapters implementing Ports Out
- Configuration adapters for email block rules and idempotency/scheduler settings

### Boot
Application composition root that wires all modules and launches Spring Boot.

**Content:**
- Main application entrypoint
- Component scanning and module wiring
- Runtime configuration composition

## 🔌 Ports and Adapters

### Ports (Interfaces)
Outbound ports are contracts defined in the domain layer (`domain/port/out`) to decouple application logic from external technologies. Input use-case contracts (`CommandBus` and `QueryBus`) belong to the Application module (`application/port/in`).

- **Ports In**: `CommandBus` and `QueryBus` define how commands and queries invoke application use cases
- **Ports Out**: define what external capabilities the application needs (output boundary)

### Adapters
Adapters are infrastructure implementations that connect external systems to ports:

- **Inbound adapters** (for example REST, Kafka, and scheduled jobs): concrete `*Impl` classes in `impl` packages translate external requests or events into calls to application use cases. Redundant internal adapter interfaces have been removed; the use-case classes still implement their typed bus contracts.
- **Outbound adapters** (for example database): implement **Ports Out** to persist and retrieve data

MapStruct mappers follow a consistent naming pattern: `[Entity][From/To][Module]Mapper`, where:
- `From[Module]` indicates data flowing from the module's infrastructure to the domain
- `To[Module]` indicates data flowing from the domain to the module's infrastructure

This separation keeps business logic independent from HTTP, database, and framework details.

## 📖 API Documentation

Once the application is running, you can access the interactive API documentation:
- **Swagger UI**: http://localhost:8080/api/swagger-ui/index.html
- **OpenAPI JSON**: http://localhost:8080/api/v3/api-docs

The API follows an **OpenAPI contract-first** approach.
Contracts are defined in `code/contract/inbound/endpoint/rest/`.

Errors from the REST exception handler use Spring's RFC 9457 `ProblemDetail` format
(`application/problem+json`): `type`, `title`, `status`, `detail`, and `instance`.
The former `date` error field is no longer returned; successful responses are unchanged.
Clients may propagate an existing trace with the optional W3C `traceparent` request header.
When a Micrometer trace is active, errors include its ID in the `X-Trace-Id` response
header and correlated logs. Tracing uses Brave; no trace exporter is configured by default.

## 🧪 Testing

### Unit Tests
```bash
cd code
mvn clean install
```

This runs the unit and architecture tests. Integration tests and the 80% JaCoCo coverage gate are compiled and run separately with the `integration-tests` profile:

### Integration Tests
Name implementation-specific tests after the class under test, retaining `Impl` before the test suffix (for example, `CreateUserUseCaseImplTest`, `EmailServiceImplTest`, and `InboxSchedulerImplTestIT`). Place those tests in the matching `impl` package. Integration tests keep the `*TestIT` suffix and run with the `integration-tests` profile.

```bash
cd code
mvn clean install -Pintegration-tests
```

The project includes:
- **Unit Tests** (`src/test/java`): Fast, isolated business logic tests
- **Architecture Tests** (`src/test/java`): Enforce architectural boundaries and dependencies
- **Integration Tests** (`src/test/java`, `*TestIT`): Database, messaging and API layer integration tests
- **Test Utils** (`src/test/java`): Builders and reusable test helpers, packaged in test JARs when shared across modules

### E2E Tests (Karate)

Karate tests are in `e2e/karate` and can run in 3 modes using `executionMode`:

- **all** (default): runs the complete suite
- **smoke**: runs only smoke-tagged tests (currently full E2E flow)
- **features**: runs feature tests excluding smoke-tagged ones

Feature folders: `users/`, `emails/`, `outbox/`, and `schedulers/` under `e2e/karate/src/test/resources/features/`.

The Outbox Redis-lock feature expects a short polling interval so the event is published within the Karate wait after the lock is released. The E2E workflow sets `SCHEDULER_OUTBOX_POLLING_INTERVAL` to `PT2S` when starting the application.

```bash
# Default (all)
mvn -f e2e/karate/pom.xml clean test

# Smoke only
mvn -f e2e/karate/pom.xml clean test -DexecutionMode=smoke

# Feature suite excluding smoke
mvn -f e2e/karate/pom.xml clean test -DexecutionMode=features

```

Optional: override the API base URL if needed:

```bash
mvn -f e2e/karate/pom.xml clean test -DbaseUrl=http://localhost:8080/api
```

## 🔁 CI/CD

GitHub Actions workflows live in `.github/workflows/`:

| Workflow | File | What it does |
|----------|------|--------------|
| Java CI with Maven | `maven.yml` | Builds the project with `mvn package` |
| Unit Tests | `unit-tests.yml` | Runs `mvn clean verify` (unit and architecture tests) |
| Integration Tests | `integration-tests.yml` | Runs `mvn clean verify -Pintegration-tests` |
| E2E Tests | `e2e-tests.yml` | Starts the Docker infrastructure, runs the application, then runs the Karate suite |
| SonarQube | `sonarqube.yml` | Runs tests with coverage and publishes the SonarQube analysis |
| CodeQL | `codeql.yml` | Static security analysis (on push/PR and on a weekly schedule) |

## 📝 Configuration

Application configuration is organized by concerns:

- **Main**: `code/boot/src/main/resources/application.yml` - Composition layer
- **REST**: `code/infrastructure/inbound/endpoint/rest/src/main/resources/application-restserver.yml` - API configuration (port `8080`, context path `/api`)
- **Kafka consumer**: `code/infrastructure/inbound/messaging/kafka/src/main/resources/application-messaging-kafka.yml` - Kafka consumer configuration
- **Database**: `code/infrastructure/outbound/database/postgresql/src/main/resources/application-postgresql.yml` - PostgreSQL persistence and Hibernate second-level cache settings
- **Database**: `code/infrastructure/outbound/database/mongodb/src/main/resources/application-mongodb.yml` - MongoDB persistence (Outbox and Inbox events)
- **Redis**: `code/infrastructure/outbound/database/redis/src/main/resources/application-redis.yml` - Redis connection and Spring Cache TTL
- **Hibernate cache (Redisson)**: `code/infrastructure/outbound/database/redis/src/main/resources/redisson.yaml` - shared Redisson configuration for Hibernate's second-level cache, defaulting to `localhost:6379`; PostgreSQL integration tests use a generated configuration for the Redis Testcontainer
- **Message**: `code/infrastructure/outbound/event/rabbitmq/src/main/resources/application-rabbitmq.yml` - RabbitMQ / Spring Cloud Stream bindings
- **Configuration**: `code/infrastructure/outbound/configuration/src/main/resources/application-configuration.yml` - Email block rules, idempotency TTLs, scheduler policies and ShedLock TTL

**Built as a practical Hexagonal Architecture example in Java.**
