package com.fulfilment.application.monolith.fulfillment;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import org.jboss.logging.Logger;

/**
 * Associates Warehouses as fulfillment units of Products for Stores, enforcing:
 *
 * <ol>
 *   <li>a Product can be fulfilled by at most 2 different Warehouses per Store
 *   <li>a Store can be fulfilled by at most 3 different Warehouses
 *   <li>a Warehouse can store at most 5 different Products
 * </ol>
 */
@ApplicationScoped
public class FulfillmentService {

  private static final Logger LOG = Logger.getLogger(FulfillmentService.class);

  static final int MAX_WAREHOUSES_PER_PRODUCT_PER_STORE = 2;
  static final int MAX_WAREHOUSES_PER_STORE = 3;
  static final int MAX_PRODUCTS_PER_WAREHOUSE = 5;

  private final FulfillmentStore store;

  public FulfillmentService(FulfillmentStore store) {
    this.store = store;
  }

  public Fulfillment associate(Long storeId, Long productId, String warehouseCode) {
    List<Fulfillment> forStore = store.findByStoreId(storeId);
    List<Fulfillment> forWarehouse = store.findByWarehouse(warehouseCode);

    boolean alreadyAssociated =
        forStore.stream()
            .anyMatch(
                f ->
                    f.productId.equals(productId)
                        && f.warehouseBusinessUnitCode.equals(warehouseCode));
    if (alreadyAssociated) {
      throw new FulfillmentRuleException(
          "This warehouse already fulfills this product for this store.");
    }

    // 1. each product: max 2 different warehouses per store
    long warehousesForProduct =
        forStore.stream().filter(f -> f.productId.equals(productId)).count();
    if (warehousesForProduct >= MAX_WAREHOUSES_PER_PRODUCT_PER_STORE) {
      throw new FulfillmentRuleException(
          "A product can be fulfilled by at most "
              + MAX_WAREHOUSES_PER_PRODUCT_PER_STORE
              + " warehouses per store.");
    }

    // 2. each store: max 3 different warehouses (a warehouse already serving the store is no new
    // one)
    boolean warehouseAlreadyServesStore =
        forStore.stream().anyMatch(f -> f.warehouseBusinessUnitCode.equals(warehouseCode));
    long warehousesForStore =
        forStore.stream().map(f -> f.warehouseBusinessUnitCode).distinct().count();
    if (!warehouseAlreadyServesStore && warehousesForStore >= MAX_WAREHOUSES_PER_STORE) {
      throw new FulfillmentRuleException(
          "A store can be fulfilled by at most " + MAX_WAREHOUSES_PER_STORE + " warehouses.");
    }

    // 3. each warehouse: max 5 different products (a product it already stores is no new one)
    boolean warehouseAlreadyStoresProduct =
        forWarehouse.stream().anyMatch(f -> f.productId.equals(productId));
    long productsInWarehouse = forWarehouse.stream().map(f -> f.productId).distinct().count();
    if (!warehouseAlreadyStoresProduct && productsInWarehouse >= MAX_PRODUCTS_PER_WAREHOUSE) {
      throw new FulfillmentRuleException(
          "A warehouse can store at most " + MAX_PRODUCTS_PER_WAREHOUSE + " types of products.");
    }

    Fulfillment fulfillment = new Fulfillment(storeId, productId, warehouseCode);
    store.add(fulfillment);
    LOG.debugf(
        "Fulfillment staged: store=%s product=%s warehouse=%s", storeId, productId, warehouseCode);
    return fulfillment;
  }
}
