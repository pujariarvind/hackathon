package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import jakarta.ws.rs.core.MediaType;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;

@QuarkusIntegrationTest
public class WarehouseEndpointIT {

  private static final String BASE = "/warehouse";

  @Test
  @Order(1)
  void shouldListAllWarehouses() {

    given()
            .when()
            .get(BASE)
            .then()
            .statusCode(200)
            .contentType(MediaType.APPLICATION_JSON);
  }

  @Test
  @Order(2)
  void shouldCreateWarehouse() {

    String body = """
            {
              "businessUnitCode": "API-001",
              "location": "ZWOLLE-001",
              "capacity": 20,
              "stock": 5
            }
            """;

    given()
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .when()
            .post(BASE)
            .then()
            .statusCode(200)
            .body("businessUnitCode", equalTo("API-001"))
            .body("location", equalTo("ZWOLLE-001"))
            .body("capacity", equalTo(20))
            .body("stock", equalTo(5));
  }

  @Test
  @Order(3)
  void shouldGetWarehouseById() {

    given()
            .when()
            .get(BASE + "/API-001")
            .then()
            .statusCode(200)
            .body("businessUnitCode", equalTo("API-001"));
  }

  @Test
  @Order(4)
  void shouldReplaceWarehouse() {

    String body = """
            {
              "businessUnitCode": "API-001",
              "location": "AMSTERDAM-001",
              "capacity": 50,
              "stock": 10
            }
            """;

    given()
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .when()
            .put(BASE + "/API-001")
            .then()
            .statusCode(200)
            .body("location", equalTo("AMSTERDAM-001"))
            .body("capacity", equalTo(50));
  }

  @Test
  @Order(5)
  void shouldArchiveWarehouse() {

    given()
            .when()
            .delete(BASE + "/API-001")
            .then()
            .statusCode(204);
  }

  @Test
  @Order(6)
  void shouldReturn404WhenWarehouseNotFound() {

    given()
            .when()
            .get(BASE + "/UNKNOWN-999")
            .then()
            .statusCode(404);
  }

  @Test
  @Order(7)
  void shouldFailValidationForInvalidInput() {

    String invalidBody = """
            {
              "businessUnitCode": "",
              "location": "",
              "capacity": -10,
              "stock": -5
            }
            """;

    given()
            .contentType(MediaType.APPLICATION_JSON)
            .body(invalidBody)
            .when()
            .post(BASE)
            .then()
            .statusCode(400);
  }
}
