How to Build and Run the Project
Prerequisites
Java 17 or higher and Maven installed.

PostgreSQL running locally or via Docker (you can use "docker-compose up -d").

1. Configure the Database
   Create a PostgreSQL database named client_pieces_db (or update your application.properties accordingly). Ensure your credentials match:
   spring.datasource.url=jdbc:postgresql://localhost:5432/client_pieces_db
   spring.datasource.username=postgres
   spring.datasource.password=postgres
   spring.jpa.hibernate.ddl-auto=update

2. Build the Application
   Run the following command in the root directory to build the project and download dependencies:
   mvn clean install

3. Run the Application
   Start the Spring Boot application:
   mvn spring-boot:run

(The application will automatically attempt to seed initial records from the configured CSV file upon startup).

---------------

**Design Decisions & Assumptions**
Composite Primary Key (@IdClass): Since the dataset lacks an auto-incrementing surrogate ID, uniqueness is defined naturally by a composite key consisting of serialNumber, reference, and size. I implemented an @IdClass (PieceId) to map this constraint accurately in JPA.
(Could also create an auto incremented id in database and add to the three columns the constraint unique)

Soft Delete: Instead of permanently removing records via DELETE (which could break historical traceability), deletion is implemented as a logical "soft delete" (active = false).

Strict Uniqueness: If a request attempts to create a piece whose composite key already exists, the API rejects it with a 409 Conflict, preventing accidental data corruption or overwrite.

Global Error Handling: Implemented a @ControllerAdvice (GlobalExceptionHandler) to intercept technical exceptions and return clean, standardized JSON error responses with proper HTTP status codes.

Operational Monitoring: Slf4j logging (log.info / log.warn) is integrated across Controllers and Services to trace operations (such as creation, filtering, and deactivation) in real time.

**Questions for the Product Team**
What should the system behavior be if the CSV file contains a record whose unique identifier (the composite key of serial number, reference, and size) already exists in the database — should we ignore the new record, update the existing data (upsert), or treat it as a duplication error?
(Currently we just process the initial load if the database is empty to avoid these cases)

CSV Seed Behavior: Should the CSV file load only on the initial clean deployment, or should it run on every application startup (idempotent upsert vs. run-once)?

Soft-Delete Uniqueness Conflict: If a user tries to create a piece whose composite key already exists but is currently marked as inactive, should the system continue to block it with a 409 Conflict, or should it automatically reactivate the record?

Data Pagination: For the GET /pieces filtering endpoint, should we introduce pagination (Pageable) right away to protect against memory spikes on large datasets?

**What is Done**
- Database connection setup with PostgreSQL and JPA mapping for composite keys (@IdClass).

- Initial CSV file loading with robust line-by-line error handling (resilient to dirty/corrupted rows).

- GET /pieces endpoint with optional query parameter filters (returning only active records by default).

- POST /pieces endpoint for creating new records with duplicate validation (409 Conflict).

- DELETE /pieces/... endpoint implementing Logical / Soft Delete (active = false).

- Centralized global exception handling returning standardized JSON responses.

- Informative execution logging across the service and controller layers.

**What is Left to Do**
- Implement PUT and PATCH endpoints for fully or partially updating piece metadata.

- Add automated unit tests (JUnit 5 & Mockito) for Services and Integration tests (MockMvc) for Controllers.

- Add API documentation via Springdoc OpenAPI / Swagger UI.

**Time-Boxing & Prioritization Strategy (3 Hours)**
With a strict 3-hour limit, I prioritized functionality and engineering quality over scope breadth:

Hour 1 (Core & Persistence): Focused on mapping the tricky composite primary key (@IdClass), configuring PostgreSQL, and ensuring the initial CSV data loader worked cleanly without crashing on dirty records.

Hour 2 (API Endpoints & Business Rules): Implemented the filtering GET endpoint and the POST creation route with conflict checks (409 Conflict) to ensure data integrity.

Hour 3 (Refinement & Best Practices): Added the Soft Delete logic, configured the GlobalExceptionHandler for robust contract formatting, and integrated structured SLF4J logging across all components.