package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ProductValidationTest {

  @Test
  void rejectsClientSuppliedId() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"id\":99,\"name\":\"INVALID\"}")
        .post("/product")
        .then()
        .statusCode(422);
  }

  @Test
  void missingProductCannotBeReadUpdatedOrDeleted() {
    String path = "/product/9223372036854775807";
    given().get(path).then().statusCode(404);
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"MISSING\"}")
        .put(path)
        .then()
        .statusCode(404);
    given().delete(path).then().statusCode(404);
  }

  @Test
  void updatesProductAndRejectsMissingName() {
    Number id =
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\":\"COVERAGE-PRODUCT\",\"stock\":1}")
            .post("/product")
            .then()
            .statusCode(201)
            .extract()
            .path("id");
    String path = "/product/" + id;
    try {
      given().contentType(ContentType.JSON).body("{\"stock\":2}").put(path).then().statusCode(422);
      given()
          .contentType(ContentType.JSON)
          .body("{\"name\":\"COVERAGE-PRODUCT\",\"stock\":2}")
          .put(path)
          .then()
          .statusCode(200)
          .body("stock", equalTo(2));
      given().get(path).then().statusCode(200).body("stock", equalTo(2));
    } finally {
      given().delete(path).then().statusCode(204);
    }
  }
}
