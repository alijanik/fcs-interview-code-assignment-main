package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class StoreEndpointTest {

  @InjectMock LegacyStoreManagerGateway legacyStoreManagerGateway;

  @BeforeEach
  void clearPreviousMockCalls() {
    // Quarkus keeps the injected mock for the lifetime of this test application.
    // Each test asserts only on interactions caused by that test.
    clearInvocations(legacyStoreManagerGateway);
  }

  @Test
  public void createNotifiesTheLegacySystemAfterTheStoreIsSaved() {
    String uniqueName = "STORE" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"" + uniqueName + "\",\"quantityProductsInStock\":7}")
        .when()
        .post("store")
        .then()
        .statusCode(201);

    verify(legacyStoreManagerGateway, timeout(2000)).createStoreOnLegacySystem(any(Store.class));
  }

  @Test
  public void createThatFailsOnCommitNeverReachesTheLegacySystem() {
    // KALLAX already exists and names are unique: the INSERT only fails when the transaction
    // flushes/commits, which is exactly the case where the legacy system must not be told.
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"KALLAX\",\"quantityProductsInStock\":1}")
        .when()
        .post("store")
        .then()
        .statusCode(greaterThanOrEqualTo(400));

    verifyNoInteractions(legacyStoreManagerGateway);
  }

  @Test
  public void rejectedRequestDoesNotReachTheLegacySystem() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"id\":99,\"name\":\"WITHID\"}")
        .when()
        .post("store")
        .then()
        .statusCode(422);

    verify(legacyStoreManagerGateway, never()).createStoreOnLegacySystem(any(Store.class));
  }

  @Test
  public void updateNotifiesTheLegacySystemWithTheStoredStore() {
    given()
        .contentType(ContentType.JSON)
        .body("{\"name\":\"BESTÅ\",\"quantityProductsInStock\":42}")
        .when()
        .put("store/3")
        .then()
        .statusCode(200);

    verify(legacyStoreManagerGateway, timeout(2000))
        .updateStoreOnLegacySystem(argThat(s -> s.id == 3L && s.quantityProductsInStock == 42));
  }
}
