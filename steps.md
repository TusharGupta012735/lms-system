  Implementation plan:

  1. Align foundations (done)
      - Add Spring Data Redis dependency and Redis properties.
      - Enable @EnableJpaAuditing, @EnableCaching, and @EnableMethodSecurity.
      - Ensure BaseEntity auditing is active and timestamps are correctly persisted.
      - Update security route policy so endpoint-level @PreAuthorize can enforce ADMIN writes and ADMIN/STUDENT reads.

  2. Redesign the Student persistence model 
      - Add StudentStatus enum.
      - Replace the existing student schema with the requested UUID-based entity:
        id, names, email, phone, roll number, status, lazy Batch, timestamps.

      - Add unique constraints and indexes for email, roll number, batch ID, and searchable fields/status.
      - Resolve the current required Student -> User relation: the requested module does not include it, so it must be removed or
        redesigned before a migration is run.

  3. Complete repository and batch access
      - Replace StudentRepository with JpaRepository<Student, UUID> and JpaSpecificationExecutor<Student>.
      - Add typed lookup and existence methods for email and roll number.
      - Add a minimal BatchRepository if none exists, so batch validation is reliable.

  4. Build the API contract
      - Create StudentRequest, StudentUpdateRequest, StudentResponse, and a search-request/query contract.
      - Apply Jakarta validation, including an email constraint and a deliberately defined international phone regex.
      - Keep all entity details internal.

  5. Add mapping and search
      - Create a dedicated StudentMapper for entity/request/response transformations.
      - Implement StudentSpecification with optional filters for first name, last name, email, batch ID, and status.
      - Support pageable sorting through Spring’s Pageable.

  6. Implement domain errors and API handling
      - Add StudentNotFoundException, DuplicateEmailException, and DuplicateRollNumberException.
      - Add/extend a global exception handler returning consistent validation, conflict, not-found, and bad-request responses.

  7. Implement transactional services
      - Create StudentService and StudentServiceImpl.
      - Use write transactions for create/update/delete and readOnly = true for lookups/search.
      - Validate batch existence, enforce uniqueness before writes, and map only through StudentMapper.

  8. Implement secured, documented REST endpoints
      - Add POST, GET by ID, paginated GET, PUT, DELETE, and dynamic search endpoints.
      - Use ResponseEntity, correct status codes, @Valid, OpenAPI annotations, and @PreAuthorize.
      - Use a consistent base path—recommended: /api/v1/students.

  9. Add Redis caching
      - Create RedisConfig with serialization-safe cache configuration and TTLs.
      - Cache individual students by UUID and paginated list responses with deterministic keys.
      - Evict relevant student list/search caches on create, update, and delete; update/evict the per-student cache appropriately.

  10. Verify

  - Compile with Maven.
  - Add focused tests for validation, uniqueness, specification filtering, authorization, exception responses, and cache eviction
    behavior.