package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.not;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

/**
 * Exercises the Warehouse API end to end (REST, use cases, database). The tests share one database
 * and run in any order, so each one uses its own business unit codes and locations.
 */
@QuarkusTest
public class WarehouseEndpointTest {

  private static final String PATH = "warehouse";

  private static String body(String code, String location, int capacity, int stock) {
    return "{\"businessUnitCode\":\""
        + code
        + "\",\"location\":\""
        + location
        + "\",\"capacity\":"
        + capacity
        + ",\"stock\":"
        + stock
        + "}";
  }

  private static io.restassured.response.ValidatableResponse create(
      String code, String location, int capacity, int stock) {
    return given()
        .contentType(ContentType.JSON)
        .body(body(code, location, capacity, stock))
        .when()
        .post(PATH)
        .then();
  }

  @Test
  public void listsTheInitialWarehouses() {
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body(containsString("MWH.001"), containsString("MWH.012"), containsString("MWH.023"));
  }

  @Test
  public void getsWarehouseById() {
    given()
        .when()
        .get(PATH + "/1")
        .then()
        .statusCode(200)
        .body("businessUnitCode", equalTo("MWH.001"), "location", equalTo("ZWOLLE-001"));
  }

  @Test
  public void unknownOrMalformedIdIsNotFound() {
    given().when().get(PATH + "/999999").then().statusCode(404);
    given().when().get(PATH + "/not-a-number").then().statusCode(404);
    given().when().delete(PATH + "/999999").then().statusCode(404);
  }

  @Test
  public void createsAWarehouse() {
    String id =
        create("MWH.100", "VETSBY-001", 60, 10)
            .statusCode(200)
            .body(
                "businessUnitCode", equalTo("MWH.100"),
                "capacity", equalTo(60),
                "stock", equalTo(10))
            .extract()
            .path("id");

    given().when().get(PATH).then().statusCode(200).body(containsString("MWH.100"));
    given().when().delete(PATH + "/" + id).then().statusCode(204);
  }

  @Test
  public void rejectsDuplicateBusinessUnitCode() {
    create("MWH.012", "ZWOLLE-002", 20, 0).statusCode(400).body("error", containsString("MWH.012"));
  }

  @Test
  public void rejectsUnknownLocation() {
    create("MWH.101", "ATLANTIS-001", 20, 0).statusCode(400);
  }

  @Test
  public void rejectsWhenLocationIsFull() {
    // HELMOND-001 allows a single warehouse
    String id = create("MWH.200", "HELMOND-001", 20, 0).statusCode(200).extract().path("id");
    create("MWH.201", "HELMOND-001", 20, 0).statusCode(400);
    given().when().delete(PATH + "/" + id).then().statusCode(204);
  }

  @Test
  public void rejectsCapacityAboveLocationMaximum() {
    // ZWOLLE-002 allows 50 in total
    create("MWH.102", "ZWOLLE-002", 51, 0).statusCode(400);
  }

  @Test
  public void rejectsStockAboveCapacity() {
    create("MWH.103", "AMSTERDAM-002", 20, 21).statusCode(400);
  }

  @Test
  public void archivesAWarehouse() {
    String id = create("MWH.300", "EINDHOVEN-001", 30, 5).statusCode(200).extract().path("id");

    given().when().delete(PATH + "/" + id).then().statusCode(204);

    // no longer listed...
    given().when().get(PATH).then().statusCode(200).body(not(containsString("MWH.300")));
    // ...and archiving it again is not possible
    given().when().delete(PATH + "/" + id).then().statusCode(404);
  }

  @Test
  public void replacesAWarehouseKeepingTheBusinessUnitCode() {
    // MWH.023 starts at TILBURG-001 with capacity 30 and stock 27
    given()
        .contentType(ContentType.JSON)
        .body(body("MWH.023", "TILBURG-001", 35, 27))
        .when()
        .post(PATH + "/MWH.023/replacement")
        .then()
        .statusCode(200)
        .body(
            "businessUnitCode", equalTo("MWH.023"), "capacity", equalTo(35), "stock", equalTo(27));

    // exactly one active MWH.023 remains in the list, with the new capacity
    given()
        .when()
        .get(PATH)
        .then()
        .statusCode(200)
        .body("findAll { it.businessUnitCode == 'MWH.023' }.size()", equalTo(1))
        .body("find { it.businessUnitCode == 'MWH.023' }.capacity", equalTo(35));
  }

  @Test
  public void replaceRejectsStockMismatchAndTooSmallCapacity() {
    given()
        .contentType(ContentType.JSON)
        .body(body("MWH.023", "TILBURG-001", 35, 1))
        .when()
        .post(PATH + "/MWH.023/replacement")
        .then()
        .statusCode(400);

    given()
        .contentType(ContentType.JSON)
        .body(body("MWH.023", "TILBURG-001", 10, 27))
        .when()
        .post(PATH + "/MWH.023/replacement")
        .then()
        .statusCode(400);
  }

  @Test
  public void replaceUnknownWarehouseIsNotFound() {
    given()
        .contentType(ContentType.JSON)
        .body(body("MWH.999", "TILBURG-001", 20, 0))
        .when()
        .post(PATH + "/MWH.999/replacement")
        .then()
        .statusCode(404);
  }
}
