package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class ProductEndpointTest {

  @Test
  public void createsReadsAndDeletesAProductWithoutMutatingSeedData() {

    final String path = "/product";
    final String productName = "TEST-PRODUCT-1";

    String id = given()
                    .contentType(ContentType.JSON)
                    .body("{\"name\":\"" + productName + "\",\"stock\":12}")
                    .when()
                    .post(path)
                    .then()
                    .statusCode(201)
                    .extract()
                    .path("id")
                    .toString();

    given()
            .when()
            .get(path + "/" + id)
            .then()
            .statusCode(200)
            .body("name", equalTo(productName));

    given()
            .when()
            .delete(path + "/" + id)
            .then()
            .statusCode(204);

    given()
            .when()
            .get(path)
            .then()
            .statusCode(200)
            .body(not(containsString(productName)));
  }
}