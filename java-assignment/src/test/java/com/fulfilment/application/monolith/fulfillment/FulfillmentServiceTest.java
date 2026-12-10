package com.fulfilment.application.monolith.fulfillment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FulfillmentServiceTest {

  private static class InMemoryFulfillmentStore implements FulfillmentStore {
    final List<Fulfillment> all = new ArrayList<>();

    @Override
    public List<Fulfillment> findByStoreId(Long storeId) {
      return all.stream().filter(f -> f.storeId.equals(storeId)).toList();
    }

    @Override
    public List<Fulfillment> findByWarehouse(String code) {
      return all.stream().filter(f -> f.warehouseBusinessUnitCode.equals(code)).toList();
    }

    @Override
    public void add(Fulfillment fulfillment) {
      all.add(fulfillment);
    }
  }

  private InMemoryFulfillmentStore store;
  private FulfillmentService service;

  @BeforeEach
  void setUp() {
    store = new InMemoryFulfillmentStore();
    service = new FulfillmentService(store);
  }

  @Test
  void associatesWarehouseWithProductAndStore() {
    Fulfillment created = service.associate(1L, 10L, "MWH.001");

    assertEquals(1L, created.storeId);
    assertEquals(10L, created.productId);
    assertEquals("MWH.001", created.warehouseBusinessUnitCode);
    assertEquals(1, store.all.size());
  }

  @Test
  void rejectsTheSameAssociationTwice() {
    service.associate(1L, 10L, "MWH.001");

    assertThrows(FulfillmentRuleException.class, () -> service.associate(1L, 10L, "MWH.001"));
    assertEquals(1, store.all.size());
  }

  @Test
  void aProductCanBeFulfilledByAtMostTwoWarehousesPerStore() {
    service.associate(1L, 10L, "MWH.001");
    service.associate(1L, 10L, "MWH.002");

    assertThrows(FulfillmentRuleException.class, () -> service.associate(1L, 10L, "MWH.003"));

    // another store, or another product, is not affected
    service.associate(2L, 10L, "MWH.003");
    service.associate(1L, 11L, "MWH.003");
  }

  @Test
  void aStoreCanBeFulfilledByAtMostThreeDifferentWarehouses() {
    service.associate(1L, 10L, "MWH.001");
    service.associate(1L, 11L, "MWH.002");
    service.associate(1L, 12L, "MWH.003");

    assertThrows(FulfillmentRuleException.class, () -> service.associate(1L, 13L, "MWH.004"));

    // a warehouse that already serves the store may serve it for more products
    service.associate(1L, 13L, "MWH.001");
    assertEquals(4, store.all.size());
  }

  @Test
  void aWarehouseCanStoreAtMostFiveProductTypes() {
    for (long product = 1; product <= 5; product++) {
      service.associate(product, product, "MWH.001"); // different store each time
    }

    assertThrows(FulfillmentRuleException.class, () -> service.associate(6L, 6L, "MWH.001"));

    // a product it already stores for another store is not a new type
    service.associate(6L, 1L, "MWH.001");
    assertEquals(6, store.all.size());
  }
}
