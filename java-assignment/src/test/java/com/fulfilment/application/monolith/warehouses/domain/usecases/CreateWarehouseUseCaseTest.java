package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CreateWarehouseUseCaseTest {

  // AMSTERDAM-001: up to 2 warehouses, 100 capacity in total. Unknown locations resolve to null.
  private static final Map<String, Location> LOCATIONS =
      Map.of(
          "AMSTERDAM-001", new Location("AMSTERDAM-001", 2, 100),
          "HELMOND-001", new Location("HELMOND-001", 1, 45));
  private static final LocationResolver RESOLVER = LOCATIONS::get;

  private InMemoryWarehouseStore store;
  private CreateWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    store = new InMemoryWarehouseStore();
    useCase = new CreateWarehouseUseCase(store, RESOLVER);
  }

  private static Warehouse request(String code, String location, Integer capacity, Integer stock) {
    Warehouse w = new Warehouse();
    w.businessUnitCode = code;
    w.location = location;
    w.capacity = capacity;
    w.stock = stock;
    return w;
  }

  @Test
  void createsWarehouseWhenAllRulesAreMet() {
    Warehouse warehouse = request("MWH.100", "AMSTERDAM-001", 60, 10);

    useCase.create(warehouse);

    assertEquals(1, store.getAll().size());
    assertNotNull(warehouse.createdAt, "creation time is set");
    assertNull(warehouse.archivedAt);
  }

  @Test
  void rejectsBusinessUnitCodeThatAlreadyExists() {
    store.add("MWH.100", "HELMOND-001", 10, 0);

    var e =
        assertThrows(
            WarehouseValidationException.class,
            () -> useCase.create(request("MWH.100", "AMSTERDAM-001", 50, 0)));

    assertTrue(e.getMessage().contains("MWH.100"));
    assertEquals(1, store.records.size(), "nothing was created");
  }

  @Test
  void businessUnitCodeOfAnArchivedWarehouseCanBeUsedAgain() {
    Warehouse old = store.add("MWH.100", "AMSTERDAM-001", 10, 0);
    old.archivedAt = java.time.LocalDateTime.now();

    useCase.create(request("MWH.100", "AMSTERDAM-001", 50, 0));

    assertEquals(2, store.countByCode("MWH.100"));
    assertEquals(1, store.getAll().size());
  }

  @Test
  void rejectsUnknownLocation() {
    var e =
        assertThrows(
            WarehouseValidationException.class,
            () -> useCase.create(request("MWH.100", "ATLANTIS-001", 50, 0)));

    assertTrue(e.getMessage().contains("ATLANTIS-001"));
    assertTrue(store.records.isEmpty());
  }

  @Test
  void rejectsWhenLocationHasReachedMaximumNumberOfWarehouses() {
    store.add("MWH.001", "HELMOND-001", 10, 0); // HELMOND-001 allows only 1

    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(request("MWH.002", "HELMOND-001", 10, 0)));
    assertEquals(1, store.records.size());
  }

  @Test
  void archivedWarehousesDoNotCountTowardsTheLocationLimit() {
    Warehouse archived = store.add("MWH.001", "HELMOND-001", 10, 0);
    archived.archivedAt = java.time.LocalDateTime.now();

    useCase.create(request("MWH.002", "HELMOND-001", 10, 0));

    assertEquals(1, store.getAll().size());
  }

  @Test
  void rejectsCapacityAboveTheLocationMaximum() {
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(request("MWH.100", "AMSTERDAM-001", 101, 0)));
  }

  @Test
  void rejectsCapacityWhenTheLocationTotalWouldBeExceeded() {
    store.add("MWH.001", "AMSTERDAM-001", 70, 0); // 30 left at AMSTERDAM-001

    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(request("MWH.002", "AMSTERDAM-001", 31, 0)));

    // exactly what is left is fine
    useCase.create(request("MWH.002", "AMSTERDAM-001", 30, 0));
    assertEquals(2, store.getAll().size());
  }

  @Test
  void rejectsStockLargerThanCapacity() {
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(request("MWH.100", "AMSTERDAM-001", 20, 21)));
  }

  @Test
  void acceptsStockEqualToCapacity() {
    useCase.create(request("MWH.100", "AMSTERDAM-001", 20, 20));
    assertEquals(1, store.getAll().size());
  }

  @Test
  void rejectsMissingOrInvalidFields() {
    assertThrows(WarehouseValidationException.class, () -> useCase.create(null));
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(request(" ", "AMSTERDAM-001", 10, 0)));
    assertThrows(
        WarehouseValidationException.class, () -> useCase.create(request("MWH.1", null, 10, 0)));
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(request("MWH.1", "AMSTERDAM-001", null, 0)));
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(request("MWH.1", "AMSTERDAM-001", 0, 0)));
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(request("MWH.1", "AMSTERDAM-001", 10, null)));
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.create(request("MWH.1", "AMSTERDAM-001", 10, -1)));
    assertTrue(store.records.isEmpty());
  }
}
