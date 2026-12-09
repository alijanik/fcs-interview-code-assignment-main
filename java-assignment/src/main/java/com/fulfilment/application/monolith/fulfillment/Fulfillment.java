package com.fulfilment.application.monolith.fulfillment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** States that a Warehouse is a fulfillment unit of a Product for a Store. */
@Entity
@Table(
    name = "fulfillment",
    uniqueConstraints =
        @UniqueConstraint(
            columnNames = {"store_id", "product_id", "warehouse_business_unit_code"}))
public class Fulfillment {

  @Id @GeneratedValue public Long id;

  @Column(name = "store_id", nullable = false)
  public Long storeId;

  @Column(name = "product_id", nullable = false)
  public Long productId;

  @Column(name = "warehouse_business_unit_code", nullable = false)
  public String warehouseBusinessUnitCode;

  public Fulfillment() {}

  public Fulfillment(Long storeId, Long productId, String warehouseBusinessUnitCode) {
    this.storeId = storeId;
    this.productId = productId;
    this.warehouseBusinessUnitCode = warehouseBusinessUnitCode;
  }
}
