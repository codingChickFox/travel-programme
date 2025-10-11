# Backend Testing Documentation

This document describes the test pyramid strategy implemented for the Travel Manager backend application.

## Test Pyramid Overview

The backend follows a comprehensive test pyramid with three distinct levels:

```
         /\
        /  \
       / E2E \          End-to-End Tests (REST Assured)
      /______\
     /        \
    /Integration\       Integration Tests (MockMvc)
   /____________\
  /              \
 /  Unit Tests    \     Unit Tests (JUnit + Mockito)
/__________________\
```

## Test Levels

### 1. Unit Tests (Base Layer)

**Purpose**: Test individual components in isolation with mocked dependencies.

**Framework**: JUnit 5 + Mockito

**Location**: `src/test/java/com/travelmanager/service/`

**Example**: `TravelGroupServiceTest.java`

**Characteristics**:
- Fast execution (milliseconds)
- No external dependencies (database, network)
- High code coverage
- Mocked repositories and dependencies

**What is tested**:
- Service layer business logic
- Method behavior with various inputs
- Error handling and edge cases
- Interaction with mocked repositories

**Example test**:
```java
@Test
void getTravelGroupById_WhenExists_ShouldReturnGroup() {
    // Given
    when(travelGroupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
    
    // When
    TravelGroupDTO result = travelGroupService.getTravelGroupById(1L);
    
    // Then
    assertNotNull(result);
    assertEquals("Family Trip", result.getName());
    verify(travelGroupRepository, times(1)).findById(1L);
}
```

**Running unit tests**:
```bash
mvn test -Dtest=*ServiceTest
```

### 2. Integration Tests (Middle Layer)

**Purpose**: Test the interaction between multiple components (Controller + Service + Repository).

**Framework**: Spring Boot Test + MockMvc

**Location**: `src/test/java/com/travelmanager/controller/`

**Example**: `TravelGroupControllerIntegrationTest.java`

**Characteristics**:
- Moderate execution speed (seconds)
- Uses in-memory H2 database
- Tests HTTP layer with MockMvc
- Full Spring context loaded
- Validates request/response mapping
- Tests serialization/deserialization

**What is tested**:
- REST API endpoints
- Request validation
- Response status codes and bodies
- JSON serialization/deserialization
- HTTP methods (GET, POST, PUT, DELETE)
- Spring MVC configuration

**Example test**:
```java
@Test
void createTravelGroup_ShouldCreateAndReturnGroup() throws Exception {
    TravelGroupDTO newGroup = new TravelGroupDTO(null, "New Trip", "Description");
    
    mockMvc.perform(post("/travel-groups")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(newGroup)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name", is("New Trip")));
}
```

**Running integration tests**:
```bash
mvn test -Dtest=*ControllerIntegrationTest
```

### 3. End-to-End Tests (Top Layer)

**Purpose**: Test the complete application flow from HTTP request to database and back.

**Framework**: REST Assured + Spring Boot Test

**Location**: `src/test/java/com/travelmanager/e2e/`

**Example**: `TravelGroupE2ETest.java`

**Characteristics**:
- Slower execution (seconds per test)
- Real HTTP requests
- Embedded web server (random port)
- In-memory H2 database
- Tests complete user workflows
- Black-box testing approach

**What is tested**:
- Complete CRUD workflows
- Multiple API calls in sequence
- Real HTTP communication
- End-to-end data flow
- Application startup and configuration

**Example test**:
```java
@Test
void fullCRUDWorkflow_ShouldCompleteSuccessfully() {
    // Create
    Integer createdId = given()
            .contentType(ContentType.JSON)
            .body(newGroup)
        .when()
            .post("/travel-groups")
        .then()
            .statusCode(201)
        .extract()
            .path("id");
    
    // Read
    given()
        .when()
            .get("/travel-groups/" + createdId)
        .then()
            .statusCode(200);
    
    // Update
    given()
            .contentType(ContentType.JSON)
            .body(updateDTO)
        .when()
            .put("/travel-groups/" + createdId)
        .then()
            .statusCode(200);
    
    // Delete
    given()
        .when()
            .delete("/travel-groups/" + createdId)
        .then()
            .statusCode(204);
}
```

**Running E2E tests**:
```bash
mvn test -Dtest=*E2ETest
```

## Test Organization

### Package Structure
```
src/test/java/com/travelmanager/
├── service/                    # Unit tests for services
│   └── TravelGroupServiceTest.java
├── controller/                 # Integration tests for controllers
│   └── TravelGroupControllerIntegrationTest.java
├── e2e/                       # End-to-end tests
│   └── TravelGroupE2ETest.java
├── converter/                 # Unit tests for converters
│   └── EncryptedStringConverterTest.java
└── integration/               # Database integration tests
    └── TravelerEncryptionIntegrationTest.java
```

### Test Configuration

All tests use H2 in-memory database for isolation:

```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driver-class-name=org.h2.Driver
spring.jpa.hibernate.ddl-auto=create-drop
```

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=TravelGroupServiceTest
```

### Run Tests by Pattern
```bash
mvn test -Dtest=*ServiceTest        # All unit tests
mvn test -Dtest=*IntegrationTest    # All integration tests
mvn test -Dtest=*E2ETest            # All E2E tests
```

### Run with Coverage
```bash
mvn test jacoco:report
```

## Test Statistics

Current test coverage:
- **Total Tests**: 28
- **Unit Tests**: 11 (TravelGroupService + EncryptedStringConverter)
- **Integration Tests**: 9 (TravelGroupController + TravelerEncryption)
- **E2E Tests**: 4 (TravelGroup CRUD workflows)
- **Application Context Tests**: 1

## Best Practices

### Unit Tests
- Mock all external dependencies
- Test one method per test case
- Use descriptive test names (Given_When_Then format)
- Test happy path and error cases
- Verify interactions with mocks

### Integration Tests
- Use `@Transactional` to rollback changes
- Clear database state between tests
- Test HTTP status codes and response bodies
- Use real database interactions
- Test request validation

### E2E Tests
- Test complete business workflows
- Use realistic data
- Test API contract from client perspective
- Minimize number of E2E tests (slower)
- Focus on critical user journeys

## Adding New Tests

### For a New Service
1. Create unit test in `service/` package
2. Mock repository dependencies
3. Test all public methods
4. Cover edge cases and error scenarios

### For a New Controller
1. Create integration test in `controller/` package
2. Use `@AutoConfigureMockMvc`
3. Test all REST endpoints
4. Verify request/response mapping

### For a New Feature
1. Start with unit tests (TDD approach)
2. Add integration tests for API endpoints
3. Add E2E test for the complete workflow

## Continuous Integration

Tests are automatically run on:
- Pull request creation
- Push to main branch
- Scheduled builds

## Future Improvements

- [ ] Add test coverage reporting (JaCoCo)
- [ ] Add contract tests (Spring Cloud Contract)
- [ ] Add performance tests (JMeter)
- [ ] Add mutation testing (PIT)
- [ ] Increase E2E test coverage for all entities
- [ ] Add API documentation tests (Spring REST Docs)
