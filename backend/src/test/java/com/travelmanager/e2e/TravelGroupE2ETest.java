package com.travelmanager.e2e;

import com.travelmanager.config.TestSecurityConfig;
import com.travelmanager.dto.TravelGroupDTO;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * End-to-End tests for Travel Group API using REST Assured.
 * Tests the complete application stack from HTTP request to database and back.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import({TestSecurityConfig.class, com.travelmanager.config.TestAuthorizationConfig.class})
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:e2edb",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.profiles.active=test"
})
class TravelGroupE2ETest {

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/api";
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    void fullCRUDWorkflow_ShouldCompleteSuccessfully() {
        // 1. Create a new travel group
        TravelGroupDTO newGroup = new TravelGroupDTO(null, "Family Vacation", "Summer trip to Italy", null, null);
        
        Integer createdId = given()
                .contentType(ContentType.JSON)
                .body(newGroup)
            .when()
                .post("/travel-groups")
            .then()
                .statusCode(201)
                .body("name", equalTo("Family Vacation"))
                .body("description", equalTo("Summer trip to Italy"))
                .body("id", notNullValue())
            .extract()
                .path("id");

        // 2. Retrieve the created travel group by ID
        given()
            .when()
                .get("/travel-groups/" + createdId)
            .then()
                .statusCode(200)
                .body("id", equalTo(createdId))
                .body("name", equalTo("Family Vacation"))
                .body("description", equalTo("Summer trip to Italy"));

        // 3. Get all travel groups (should contain at least our created group)
        given()
            .when()
                .get("/travel-groups")
            .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("find { it.id == " + createdId + " }.name", equalTo("Family Vacation"));

        // 4. Update the travel group
        TravelGroupDTO updateDTO = new TravelGroupDTO(createdId.longValue(), 
                "Family Vacation Updated", "Summer trip to Italy and France", null, null);
        
        given()
                .contentType(ContentType.JSON)
                .body(updateDTO)
            .when()
                .put("/travel-groups/" + createdId)
            .then()
                .statusCode(200)
                .body("id", equalTo(createdId))
                .body("name", equalTo("Family Vacation Updated"))
                .body("description", equalTo("Summer trip to Italy and France"));

        // 5. Verify the update persisted
        given()
            .when()
                .get("/travel-groups/" + createdId)
            .then()
                .statusCode(200)
                .body("name", equalTo("Family Vacation Updated"))
                .body("description", equalTo("Summer trip to Italy and France"));

        // 6. Delete the travel group
        given()
            .when()
                .delete("/travel-groups/" + createdId)
            .then()
                .statusCode(204);

        // 7. Verify deletion - should return error when trying to get deleted group
        given()
            .when()
                .get("/travel-groups/" + createdId)
            .then()
                .statusCode(404); // Should return 404 Not Found for deleted resource
    }

    @Test
    void createMultipleTravelGroups_ShouldSucceed() {
        // Create first group
        TravelGroupDTO group1 = new TravelGroupDTO(null, "Friends Trip", "Weekend getaway", null, null);
        
        Integer id1 = given()
                .contentType(ContentType.JSON)
                .body(group1)
            .when()
                .post("/travel-groups")
            .then()
                .statusCode(201)
                .body("name", equalTo("Friends Trip"))
            .extract()
                .path("id");

        // Create second group
        TravelGroupDTO group2 = new TravelGroupDTO(null, "Business Trip", "Conference in Berlin", null, null);
        
        Integer id2 = given()
                .contentType(ContentType.JSON)
                .body(group2)
            .when()
                .post("/travel-groups")
            .then()
                .statusCode(201)
                .body("name", equalTo("Business Trip"))
            .extract()
                .path("id");

        // Verify both exist
        given()
            .when()
                .get("/travel-groups")
            .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(2))
                .body("find { it.id == " + id1 + " }.name", equalTo("Friends Trip"))
                .body("find { it.id == " + id2 + " }.name", equalTo("Business Trip"));
    }

    @Test
    void getNonExistentTravelGroup_ShouldReturn500() {
        given()
            .when()
                .get("/travel-groups/99999")
            .then()
                .statusCode(404); // Service throws ResourceNotFoundException for not found
    }

    @Test
    void createTravelGroupWithMinimalData_ShouldSucceed() {
        TravelGroupDTO minimalGroup = new TravelGroupDTO(null, "Minimal Group", null, null, null);
        
        given()
                .contentType(ContentType.JSON)
                .body(minimalGroup)
            .when()
                .post("/travel-groups")
            .then()
                .statusCode(201)
                .body("name", equalTo("Minimal Group"))
                .body("description", nullValue())
                .body("id", notNullValue());
    }
}
