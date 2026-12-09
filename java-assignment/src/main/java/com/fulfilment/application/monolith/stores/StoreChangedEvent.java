package com.fulfilment.application.monolith.stores;

/** Fired when a Store has been created or updated, so the legacy system can be informed. */
public record StoreChangedEvent(Store store, Type type) {

  public enum Type {
    CREATED,
    UPDATED
  }
}
