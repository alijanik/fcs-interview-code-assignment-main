package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;

/**
 * Propagates Store changes to the legacy system, but only once the database transaction that made
 * the change has been committed successfully.
 *
 * <p>{@code TransactionPhase.AFTER_SUCCESS} makes the container call this observer after the commit.
 * If the transaction rolls back (including a failure during the commit itself, such as a unique
 * constraint violation), the observer is never called, so the legacy system never receives data
 * that we did not actually store.
 */
@ApplicationScoped
public class StoreLegacySyncObserver {

  @Inject LegacyStoreManagerGateway legacyStoreManagerGateway;

  void onStoreChanged(@Observes(during = TransactionPhase.AFTER_SUCCESS) StoreChangedEvent event) {
    switch (event.type()) {
      case CREATED -> legacyStoreManagerGateway.createStoreOnLegacySystem(event.store());
      case UPDATED -> legacyStoreManagerGateway.updateStoreOnLegacySystem(event.store());
    }
  }
}
