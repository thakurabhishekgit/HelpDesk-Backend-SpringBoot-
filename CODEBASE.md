# EHTS API — Codebase Guide

Spring Boot 4 / Java 21 REST API that mirrors the .NET **EHTS** helpdesk backend. It serves the React SPA at `http://localhost:5173` on port **5283**, uses **PostgreSQL** (`HelpDesk` database), and exposes the same JSON contracts as the C# API (camelCase, `EnumDetailDto`, `PagedResultDto`).

---

## 1. High-level architecture

```
HTTP Request
    │
    ▼
web (Controllers)          ← thin REST layer, @Valid DTOs in/out
    │
    ▼
service (Business logic)   ← transactions, rules, orchestration
    │
    ├──► repository (JPA)  ← database access
    ├──► mapper            ← Entity → DTO (explicit, no reflection)
    └──► security / realtime / external (JWT, SignalR, Graph)
    │
    ▼
domain.entity + domain.enums   ← persistence model
    │
    ▼
PostgreSQL (PascalCase quoted columns, soft-delete filter)
```

**Request flow example — create ticket**

1. `POST /api/tickets` → `TicketsController.create(@Valid CreateTicketRequest)`
2. `TicketService.create()` loads current user, calls `TicketClassificationService.classify()`
3. Ticket entity saved; `TicketEmailMessage` row recorded
4. `TicketMapper.toDetail()` builds `TicketDetailDto` for JSON response

---

## 2. Project layout

| Package | Role | File count (approx.) |
|---------|------|----------------------|
| `com.newmark.ehts` | Application entry point | 1 |
| `config` | `.env` loading, typed settings, dev seed data | 3 |
| `domain.entity` | JPA entities (one class per table) | 27 entities + `AuditableEntity` + `IntEnumConverter` |
| `domain.enums` | Domain enums stored as integers in DB | 18 enums + `IntEnum` / `IntEnums` helpers |
| `repository` | Spring Data JPA repositories | 26 |
| `dto.*` | API contract types (records), grouped by resource | ~116 files |
| `mapper` | Entity → DTO conversion | 7 |
| `service` | Business logic | 14 |
| `web` | REST controllers + global exception handler | 16 |
| `security` | JWT, filter chain, `CurrentUser`, role constants | 6 |
| `realtime` | SignalR-compatible WebSocket hub | 8 |

---

## 3. Maven dependencies

Defined in `pom.xml`:

| Dependency | Purpose |
|------------|---------|
| **spring-boot-starter-webmvc** | REST API, Jackson JSON, embedded Tomcat |
| **spring-boot-starter-data-jpa** | Hibernate ORM, Spring Data repositories, transactions |
| **spring-boot-starter-security** | Authentication, authorization, BCrypt, filter chain |
| **spring-boot-starter-validation** | Bean Validation (`@Valid`, `@NotBlank`, etc.) on DTO records |
| **spring-boot-starter-websocket** | WebSocket support for SignalR hub |
| **postgresql** (runtime) | JDBC driver for PostgreSQL |
| **jjwt-api / jjwt-impl / jjwt-jackson** (0.12.6) | Create and verify JWT access tokens |
| **dotenv-java** (3.2.0) | Load `.env` into JVM system properties at startup |
| **jackson-databind** | JSON serialization (records, enums, Graph API responses) |
| **lombok** (optional) | `@Getter` / `@Setter` on JPA entities (compile-time code generation) |
| **spring-boot-starter-*-test** (test) | JUnit / Spring test support |

**Runtime:** Java 21, Spring Boot 4.0.0.

---

## 4. Configuration

### 4.1 Environment

- **`.env`** (project root) — loaded by `DotenvLoader` before Spring starts; values become system properties.
- **`application.yml`** — binds `${DB_URL}`, `${JWT_SIGNING_KEY}`, CORS origins, Azure AD IDs, AI flags, etc.

Key settings:

| Setting | Meaning |
|---------|---------|
| `server.port` | Default `5283` |
| `spring.jpa.hibernate.ddl-auto` | `update` — schema evolves with entities |
| `spring.jpa.hibernate.naming.physical-strategy` | `PhysicalNamingStrategyStandardImpl` — keeps PascalCase column names |
| `hibernate.globally_quoted_identifiers` | `"CreatedAt"` not `created_at` (matches .NET / existing DB) |
| `spring.jpa.open-in-view` | `false` — no lazy-loading outside transactions (best practice) |
| `ehts.environment` | `Development` vs production — toggles dev login endpoints |

### 4.2 Typed configuration records

- `AppProperties` — `@ConfigurationProperties(prefix = "ehts")` for environment, CORS, AI, Azure AD
- `JwtProperties` — issuer, audience, signing key, expiry hours

Both are registered via `@ConfigurationPropertiesScan` on the main application class.

---

## 5. Domain layer

### 5.1 `AuditableEntity` (base class)

All business tables extend this `@MappedSuperclass`:

- `id` (UUID), `organizationId`, audit fields (`createdAt`, `createdBy`, `modifiedAt`, …)
- **Soft delete:** `isDeleted`, `deletedAt`, `deletedBy` + `softDelete(actorId)` helper
- Optimistic concurrency: `rowVersion` (read-only from DB)

### 5.2 Entities (one file per table)

Examples: `User`, `Ticket`, `Department`, `Incident`, `KnowledgeArticle`, `TicketEmailMessage`, `InboundEmailMessage`, …

Common patterns on entities:

| Annotation / pattern | Where | Why |
|---------------------|-------|-----|
| `@Entity` | All entities | JPA managed type |
| `@Table(name = "Tickets")` | All entities | Explicit table name (PascalCase) |
| `@SQLRestriction("\"IsDeleted\" = false")` | All entities | Hibernate auto-filters soft-deleted rows |
| `@Column(name = "Subject")` | Field level | PascalCase column names |
| `@Convert(converter = IntEnumConverter.*.class)` | Enum fields | Store enums as `int` in DB, same as .NET |
| `@ManyToOne` + `@JoinColumn(insertable=false, updatable=false)` | FK navigations | Read-only joins; writes use UUID FK columns |
| `@OneToMany(mappedBy = …)` | Collections | Lazy-loaded children (e.g. ticket comments) |
| Lombok `@Getter` / `@Setter` | Entities | Reduce boilerplate |

### 5.3 Enums (`IntEnum` pattern)

Domain enums implement `IntEnum` with a numeric `getValue()` matching the .NET database:

- `UserRole` (includes `AdministrationAgent=10`, `FinanceAgent=11`)
- `TicketStatus`, `TicketPriority`, `IncidentStatus`, `DepartmentCode`, …

Helpers:

- **`IntEnums.fromValue()`** — DB integer → enum (JPA converter)
- **`IntEnums.fromNameOrValue()`** — JSON string or number → enum
- **`@JsonValue` / `@JsonCreator`** on enums — Jackson serializes as int or accepts name in requests

### 5.4 `IntEnumConverter`

Central `AttributeConverter` implementations (`UserRoleConv`, `TicketStatusConv`, …) map each enum type to/from `Integer` columns. Registered per-field with `@Convert`, not globally.

---

## 6. DTO layer (API contract)

DTOs are **Java records** in `dto.*` packages, named to match the C# `EHTS.Application` types so the SPA contract is obvious.

### 6.1 Common types (`dto.common`)

| Type | Role |
|------|------|
| `EnumDetailDto` | `{ value, name }` — every enum in JSON responses |
| `AuditMetadataDto` | Created/modified/deleted metadata from `AuditableEntity` |
| `PagedResultDto<T>` | `{ items, totalCount, skip, take, page, totalPages, hasNextPage, hasPreviousPage }` |

Pagination helper: `PagedResultDto.slice(all, skip, take)` clamps `take` to 1–100.

### 6.2 Package map

| Package | Examples |
|---------|----------|
| `dto.auth` | `LoginConfigDto`, `AuthResponseDetailDto`, `DevLoginRequest` |
| `dto.user` | `UserProfileDetailDto`, `UserDetailDto`, `AgentUserDetailDto` |
| `dto.ticket` | `TicketDetailDto`, `CreateTicketRequest` (subject + description only) |
| `dto.department` | `DepartmentDetailDto`, `CategoryDetailDto`, `SeedTaxonomyResultDto` |
| `dto.incident` | `IncidentDetailDto`, `LinkedTicketSummaryDto` |
| `dto.sla` | `TicketSlaClockDetailDto` (includes computed SLA fields) |
| `dto.knowledge` | `KnowledgeArticleDetailDto`, `SaveKnowledgeArticleRequest` |
| `dto.ai` | `TicketClassificationResultDto`, `DuplicateTicketDetectionResultDto` |
| `dto.notification` | `InAppNotificationDetailDto`, `UnreadNotificationCountDto` |
| `dto.feedback` / `dto.org` / `dto.metadata` / `dto.email` | Matching EHTS shapes |

### 6.3 Validation on write DTOs

Jakarta Bean Validation on request records:

- `@NotBlank`, `@NotNull`, `@NotEmpty`, `@Email`, `@Size`, `@Valid` (nested lists)

Controllers use `@Valid @RequestBody` so invalid payloads return **400 Problem JSON** from `GlobalExceptionHandler`.

---

## 7. Mappers (explicit, no MapStruct)

Located in `com.newmark.ehts.mapper`, each is a `@Component`:

| Mapper | Responsibility |
|--------|----------------|
| `ReferenceMapper` | `UserReferenceDto`, `DepartmentReferenceDto`, org ref — never exposes password or photo bytes |
| `UserMapper` | Profile, detail, summary, agent, department access |
| `TicketMapper` | Summary, detail, comments, history, attachments, email activity, SLA/history activity items |
| `DepartmentMapper` | Department / category / subcategory trees |
| `IncidentMapper` | Incident summary/detail, updates, subscribers, linked tickets |
| `SlaMapper` | Policies, tiers, clocks (with computed fields), events |
| `OrganizationMapper` | Org summary/detail with counts |

**Rules enforced in mappers:**

- Enums → `EnumDetailDto.of(enum)` in responses, never raw ints
- Users → `hasProfilePhoto: boolean`, not byte arrays
- Nested refs → small DTOs (`id`, `email`, `displayName`, …)
- Audit → `AuditMetadataDto.from(entity)`

---

## 8. Repositories

Spring Data JPA interfaces extending:

```java
JpaRepository<Entity, UUID>
JpaSpecificationExecutor<Entity>  // optional, for future dynamic queries
```

Naming convention methods: `findByTicketId`, `findByUserId`, `findByIncidentIdAndUserId`, etc.

No custom `@Query` in most cases — services often `findAll()` + stream filters for parity with the first .NET port (can be optimized later).

---

## 9. Services

Each `@Service` class owns one business area:

| Service | Highlights |
|---------|------------|
| `AuthService` | Dev/admin login, Microsoft Graph JIT provisioning, JWT issuance |
| `UserService` | Profile, directory, photo bytes, admin user CRUD, department access |
| `TicketService` | Queues, CRUD, comments, followers, attachments, email activity, duplicate check |
| `TicketClassificationService` | Keyword-based AI classify + taxonomy/public-issues context |
| `IncidentService` | Public incidents, subscribe, updates, ticket linking, promote-from-ticket |
| `DepartmentService` | Taxonomy CRUD, agent candidates, add agent |
| `KnowledgeService` | Article CRUD, publish state, stub PDF attachments |
| `SlaService` | Policy/tier admin, per-ticket SLA clocks and events |
| `NotificationService` | In-app notifications, read/unread |
| `OrganizationService` | Multi-tenant org admin |
| `FeedbackService` | Platform feedback |
| `MetadataService` | Enum catalog for SPA dropdowns |
| `MicrosoftGraphService` | `RestClient` calls to Graph `/me` and profile photo |

**`@Transactional`** on write methods ensures atomic DB updates (create ticket + email row + history, etc.).

---

## 10. Web layer (controllers)

All controllers are `@RestController` with `@RequestMapping("/api/...")`.

| Controller | Base path | Notes |
|------------|-----------|-------|
| `AuthController` | `/api/auth` | Public login-config, dev/admin/MS login |
| `TicketsController` | `/api/tickets` | Largest surface — queues, activity, email-activity |
| `UsersController` | `/api/users` | `/me`, photo, directory, admin CRUD |
| `DepartmentsController` | `/api/departments` | Taxonomy + agent-candidates/agents |
| `IncidentsController` | `/api/incidents` | Subscriptions, updates, linked tickets |
| `SlaController` | `/api/sla` | Admin policies; ticket SLA read |
| `KnowledgeController` | `/api/knowledge` | Published vs manage (admin) |
| `AiController` | `/api/ai` | Classify + LLM context endpoints |
| `EmailController` | `/api/email` | Admin test stub (503 until Graph configured) |
| `NotificationsController` | `/api/notifications` | |
| `FeedbackController` | `/api/feedback` | |
| `OrganizationsController` | `/api/organizations` | Admin only |
| `MetadataController` | `/api/metadata` | `/enums` |
| `HealthController` | `/health` | Public health check |

### HTTP mapping annotations used

| Annotation | Usage |
|------------|--------|
| `@GetMapping` / `@PostMapping` / `@PutMapping` / `@PatchMapping` / `@DeleteMapping` | Route handlers |
| `@PathVariable` | UUID path segments (`/{id}`) |
| `@RequestParam` | Pagination (`skip`, `take`), filters |
| `@RequestBody` | JSON body → DTO record |
| `@RequestPart` | Multipart file upload (knowledge PDF stub) |
| `@ResponseStatus` | 201 Created, 204 No Content |
| `@PreAuthorize(AuthRoles.ADMIN \| AuthRoles.AGENT)` | Method-level security |

---

## 11. Security

### 11.1 Stateless JWT

1. Login → `JwtService.create(user, roles)` builds signed JWT (JJWT 0.12, HMAC-SHA key)
2. Claims mirror .NET: `sub` = user UUID, Microsoft-style role claim URI, `email`, `org_id`, `role_tier`
3. `JwtAuthFilter` (extends `OncePerRequestFilter`) reads `Authorization: Bearer …` or `access_token` query param on `/hubs/**`
4. Sets `SecurityContextHolder` with `ROLE_*` authorities for `@PreAuthorize`

### 11.2 Role constants (`AuthRoles`)

- `ADMIN` → `hasRole('SystemAdmin')`
- `AGENT` → includes SystemAdmin, ITAgent, FacilitiesAgent, HRAgent, TransportAgent, DepartmentManager, Director, **AdministrationAgent**, **FinanceAgent**

### 11.3 Other security pieces

| Class | Role |
|-------|------|
| `SecurityConfig` | Filter chain: CSRF off, CORS, stateless sessions, public auth/health |
| `PasswordEncoder` | BCrypt strength 11 for dev/admin passwords |
| `CurrentUser` | `@Component` — reads authenticated user UUID from security context |
| `@EnableMethodSecurity` | Enables `@PreAuthorize` on controller methods |

---

## 12. Realtime (SignalR compatibility)

Package `realtime` implements enough of the **ASP.NET SignalR JSON protocol** for the React client:

| Class | Role |
|-------|------|
| `SignalRWebSocketConfig` | Registers WebSocket handler at `/hubs/ehts` |
| `SignalRNegotiateController` | `POST /hubs/ehts/negotiate` — returns connection info |
| `SignalRProtocol` | Frame splitting ( `\u001e` ), handshake, ping, completion messages |
| `SignalRHubHandler` | WebSocket message handling |
| `SignalRConnectionRegistry` | Active connections |
| `SignalRRealtimeNotifier` | Push events to connected clients |
| `EhtsHubGroups` | Group naming (e.g. per user / ticket) |

JWT auth for hubs uses the same token via query string (SPA MSAL / SignalR client pattern).

---

## 13. Cross-cutting concerns

### 13.1 `GlobalExceptionHandler` (`@RestControllerAdvice`)

Maps exceptions to **RFC 7807-style Problem JSON** (`application/problem+json`):

| Exception | HTTP status |
|-----------|-------------|
| `MethodArgumentNotValidException` | 400 + field errors |
| `BadCredentialsException` | 401 |
| `AccessDeniedException` | 403 |
| `NoSuchElementException` | 404 |
| `GraphException` | 502 |
| `IllegalArgumentException` / `IllegalStateException` | 400 |
| Other | 500 (logged) |

### 13.2 Dev bootstrap

`DevDataInitializer` (`ApplicationRunner`, `@Component`):

- Only when `ehts.environment` is Development
- Seeds org **NMRK** and admin `admin@nmrk.com` / `DevPassword1!` if DB is empty

---

## 14. Annotations reference (by layer)

### Spring Boot / Core

| Annotation | Files | Purpose |
|------------|-------|---------|
| `@SpringBootApplication` | `EhtsApiApplication` | Auto-config + component scan |
| `@ConfigurationPropertiesScan` | Main class | Discover `@ConfigurationProperties` records |
| `@Configuration` | `SecurityConfig`, WebSocket config | `@Bean` definitions |
| `@Component` | Filters, mappers, `CurrentUser`, hub handlers | Stereotype for generic beans |
| `@Service` | All `*Service` classes | Business layer stereotype |
| `@RestController` | All controllers | REST + JSON |
| `@RestControllerAdvice` | `GlobalExceptionHandler` | Global exception mapping |
| `@Bean` | Security, CORS, password encoder | Explicit factory methods |
| `@EnableMethodSecurity` | `SecurityConfig` | `@PreAuthorize` support |
| `@EnableConfigurationProperties` | `SecurityConfig` | Bind JWT/App properties |

### Spring Web

| Annotation | Purpose |
|------------|---------|
| `@RequestMapping`, `@GetMapping`, … | Route mapping |
| `@PathVariable`, `@RequestParam`, `@RequestBody` | Parameter binding |
| `@ResponseStatus` | Set HTTP status without `ResponseEntity` |
| `@Valid` | Trigger Bean Validation on request DTOs |

### Spring Data JPA

| Annotation | Purpose |
|------------|---------|
| Repository interfaces (no `@Repository` needed) | Spring Data generates implementations |
| `@Entity`, `@Table`, `@Column` | ORM mapping |
| `@Id`, `@MappedSuperclass` | Identity and inheritance |
| `@ManyToOne`, `@OneToMany`, `@JoinColumn` | Associations |
| `@Convert` | Enum ↔ integer columns |
| `@Converter` | JPA attribute converter classes |

### Hibernate 6

| Annotation | Purpose |
|------------|---------|
| `@SQLRestriction` | Global WHERE clause (soft delete) |

### Jakarta Validation

| Annotation | On | Purpose |
|------------|-----|---------|
| `@NotBlank`, `@NotNull`, `@NotEmpty` | DTO record components | Required fields |
| `@Email`, `@Size` | Auth/user DTOs | Format constraints |

### Spring Security

| Annotation | Purpose |
|------------|---------|
| `@PreAuthorize("hasRole('…')")` | Method-level authorization |
| `@PreAuthorize(AuthRoles.AGENT)` | Shared SpEL constants |

### Jackson

| Annotation | Purpose |
|------------|---------|
| `@JsonValue` | Serialize enum as integer |
| `@JsonCreator` | Deserialize enum from int or name |
| `@JsonIgnoreProperties(ignoreUnknown = true)` | Graph API response DTOs |

### Lombok

| Annotation | Purpose |
|------------|---------|
| `@Getter` / `@Setter` | Entity accessors |

### Transactional

| Annotation | Purpose |
|------------|---------|
| `@Transactional` | Service write methods — atomic DB operations |

---

## 15. Concepts and advanced patterns used

### Architecture patterns

1. **Layered architecture** — Controller → Service → Repository → Entity (strict separation)
2. **DTO pattern** — API types decoupled from JPA entities; SPA never sees entity shape
3. **Mapper pattern** — Manual, explicit mappers (not MapStruct/reflection) for predictable JSON
4. **Repository pattern** — Spring Data JPA abstracts CRUD and query methods
5. **Soft delete** — Logical delete via `IsDeleted` + Hibernate `@SQLRestriction`
6. **Multi-tenancy by organization** — `organizationId` on all auditable rows

### Java / Spring advanced features

1. **Java 21 records** — Immutable DTOs and config types with compact syntax
2. **Configuration properties as records** — Type-safe `application.yml` binding with compact constructors
3. **Method security (SpEL)** — `@PreAuthorize` with reusable `AuthRoles` constants
4. **Custom `OncePerRequestFilter`** — JWT parsing before Spring Security username/password flow
5. **Stateless security** — `SessionCreationPolicy.STATELESS` (no server sessions)
6. **Open-in-view disabled** — Avoids lazy-loading surprises and long DB sessions
7. **ApplicationRunner** — Startup seed logic after context is ready
8. **Problem Details responses** — Consistent error JSON for the SPA

### JPA / Hibernate advanced features

1. **Attribute converters** — Generic `IntEnumConverter.Base<E>` for all int-backed enums
2. **Globally quoted identifiers** — PostgreSQL compatibility with PascalCase legacy schema
3. **Physical naming strategy** — Preserves `@Column` names exactly (no snake_case rewrite)
4. **`ddl-auto: update`** — Schema migration driven by entity changes (dev/local)
5. **Read-only association mappings** — FK columns writable; `@ManyToOne` navigations read-only

### Integration patterns

1. **JWT (JJWT)** — HMAC-signed tokens with issuer/audience validation
2. **Microsoft Graph REST client** — `RestClient` (Spring 6+) for Entra profile + photo; JIT user provisioning
3. **SignalR protocol subset** — Custom WebSocket hub for realtime without ASP.NET host
4. **Keyword AI fallback** — `TicketClassificationService` taxonomy scoring when LLM is off (same strategy as .NET fallback)
5. **Stub storage** — Attachments/knowledge use `stub://` paths until Azure Blob is wired
6. **Email audit trail** — `TicketEmailMessage` persisted on assign/status without sending mail

### Domain modeling techniques

1. **Int-backed enums** — Shared contract with .NET DB and SPA (`EnumDetailDto`)
2. **Effective-dated roles** — `UserRoleAssignment` with `effectiveFrom` / `effectiveTo` / `isCurrentlyActive()`
3. **Computed SLA fields** — `TicketSlaClock.elapsedMinutes()` etc., exposed via `SlaMapper.toClock()`
4. **Activity feed composition** — Ticket history + SLA events merged in `TicketService.activity()`
5. **Duplicate detection** — Token overlap scoring across tickets and incidents

---

## 16. API ↔ SPA contract rules

1. **camelCase** JSON property names (Java record component names serialize as-is)
2. **Enums in responses** always `{ "value": 1, "name": "Open" }` via `EnumDetailDto`
3. **Lists** use `PagedResultDto` with `items`, `totalCount`, `hasNextPage`
4. **Create ticket** body is only `{ subject, description }` — server classifies department/category/priority
5. **Login config** returns `{ environment, devLoginEnabled, adminLoginEnabled }` (MSAL config stays on frontend env)
6. **Profile photos** — API returns bytes from `/api/users/{id}/photo`; DTOs only expose `hasProfilePhoto`

---

## 17. Running locally

```bash
# Ensure PostgreSQL HelpDesk DB exists and .env has DB_URL, JWT_SIGNING_KEY, etc.
./mvnw spring-boot:run
# API: http://localhost:5283
# Dev login: admin@nmrk.com / DevPassword1!  (when EHTS_ENVIRONMENT=Development)
```

Compile only:

```bash
./mvnw -q compile
```

---

## 18. Out of scope (current codebase)

- Inbound Graph mail poller (entity `InboundEmailMessage` exists for schema only)
- Azure Blob storage (stub paths on attachments)
- Full LLM integration (keyword classifier + context endpoints only)
- SignalR scale-out / Redis backplane

---

## 19. Related projects

| Project | Path | Relationship |
|---------|------|--------------|
| EHTS (.NET) | `C:\Users\AS162723\Desktop\EHTS` | Source of truth for DTO names and endpoints |
| React SPA | `http://localhost:5173` | Primary API consumer |

This document reflects the codebase after the **production DTO and model split** — typed DTOs, one entity per file, explicit mappers, and parity with the updated EHTS Application layer.
