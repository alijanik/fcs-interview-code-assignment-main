package com.fulfilment.application.monolith.fulfillment;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class FulfillmentRepository implements FulfillmentStore, PanacheRepository<Fulfillment> {

  @Override
  public List<Fulfillment> findByStoreId(Long storeId) {
    return list("storeId", storeId);
  }

  @Override
  public List<Fulfillment> findByWarehouse(String warehouseBusinessUnitCode) {
    return list("warehouseBusinessUnitCode", warehouseBusinessUnitCode);
  }

  @Override
  public void add(Fulfillment fulfillment) {
    persist(fulfillment);
  }
}
