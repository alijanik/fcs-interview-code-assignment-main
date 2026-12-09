package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;

import io.quarkus.test.junit.QuarkusIntegrationTest;
import io.restassured.http.ContentType;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Integration test against the packaged application (requires a reachable PostgreSQL database). */
@QuarkusIntegrationTest
public class WarehouseEndpointIT {

  @Test
  public void createsListsGetsAndArchivesAWarehouse() {
    final String path = "warehouse";
    final String code = "IT-" + UUID.randomUUID().toString().substring(0, 8);

    String id =
        given()
            .contentType(ContentType.JSON)
            .body(
                "{\"businessUnitCode\":\""
                    + code
                    + "\",\"location\":\"AMSTERDAM-001\",\"capacity\":50,\"stock\":10}")
            .when()
            .post(path)
            .then()
            .statusCode(201)
            .extract()
            .path("id");

    given()
        .when()
        .get(path + "/" + id)
        .then()
        .statusCode(200)
        .body("businessUnitCode", containsString(code));
    given().when().get(path).then().statusCode(200).body(containsString(code));

    given().when().delete(path + "/" + id).then().statusCode(204);
    given().when().get(path).then().statusCode(200).body(not(containsString(code)));
  }
}
