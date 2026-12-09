package com.fulfilment.application.monolith.fulfillment;

import java.util.List;

/** What the fulfillment rules need from persistence. */
public interface FulfillmentStore {

  List<Fulfillment> findByStoreId(Long storeId);

  List<Fulfillment> findByWarehouse(String warehouseBusinessUnitCode);

  void add(Fulfillment fulfillment);
}
