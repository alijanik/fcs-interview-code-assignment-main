package com.fulfilment.application.monolith.fulfillment;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class FulfillmentEndpointTest {

  private static io.restassured.response.ValidatableResponse associate(
      long storeId, long productId, String warehouse) {
    return given()
        .contentType(ContentType.JSON)
        .body(
            "{\"storeId\":"
                + storeId
                + ",\"productId\":"
                + productId
                + ",\"warehouseBusinessUnitCode\":\""
                + warehouse
                + "\"}")
        .when()
        .post("fulfillment")
        .then();
  }

  @Test
  public void associatesAndListsByStore() {
    long id =
        Long.parseLong(associate(1, 2, "MWH.001").statusCode(201).extract().path("id").toString());

    given()
        .when()
        .get("fulfillment?storeId=1")
        .then()
        .statusCode(200)
        .body(containsString("MWH.001"));

    associate(1, 2, "MWH.001").statusCode(409); // duplicate
    given().when().delete("fulfillment/" + id).then().statusCode(204);
  }

  @Test
  public void unknownStoreProductOrWarehouseIsNotFound() {
    associate(9999, 1, "MWH.001").statusCode(404);
    associate(1, 9999, "MWH.001").statusCode(404);
    associate(1, 1, "MWH.404").statusCode(404);
  }

  @Test
  public void aProductHasAtMostTwoWarehousesPerStore() {
    // store 2 / product 3
    long first =
        Long.parseLong(associate(2, 3, "MWH.001").statusCode(201).extract().path("id").toString());
    long second =
        Long.parseLong(associate(2, 3, "MWH.012").statusCode(201).extract().path("id").toString());
    associate(2, 3, "MWH.023").statusCode(409);
    given().when().delete("fulfillment/" + first).then().statusCode(204);
    given().when().delete("fulfillment/" + second).then().statusCode(204);
  }
}
