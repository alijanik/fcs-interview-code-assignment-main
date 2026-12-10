package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ArchiveWarehouseUseCaseTest {

  private InMemoryWarehouseStore store;
  private ArchiveWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    store = new InMemoryWarehouseStore();
    useCase = new ArchiveWarehouseUseCase(store);
  }

  @Test
  void marksTheActiveWarehouseAsArchivedAndKeepsTheRecord() {
    Warehouse warehouse = store.add("MWH.001", "ZWOLLE-001", 40, 10);

    useCase.archive(warehouse);

    assertNotNull(warehouse.archivedAt);
    assertEquals(1, store.records.size(), "record is kept as history");
    assertTrue(store.getAll().isEmpty(), "but it is no longer active");
    assertNull(store.findByBusinessUnitCode("MWH.001"));
  }

  @Test
  void failsWhenTheWarehouseIsAlreadyArchived() {
    Warehouse warehouse = store.add("MWH.001", "ZWOLLE-001", 40, 10);
    warehouse.archivedAt = LocalDateTime.now().minusDays(1);

    assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(warehouse));
  }

  @Test
  void failsWhenThereIsNoActiveWarehouseWithThatCode() {
    Warehouse unknown = new Warehouse();
    unknown.businessUnitCode = "MWH.404";

    assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(unknown));
  }

  @Test
  void failsOnMissingWarehouse() {
    assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(null));
  }
}
