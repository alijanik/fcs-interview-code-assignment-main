package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ReplaceWarehouseUseCaseTest {

  private static final Map<String, Location> LOCATIONS =
      Map.of(
          "TILBURG-001", new Location("TILBURG-001", 1, 40),
          "AMSTERDAM-001", new Location("AMSTERDAM-001", 2, 100));
  private static final LocationResolver RESOLVER = LOCATIONS::get;

  private InMemoryWarehouseStore store;
  private ReplaceWarehouseUseCase useCase;

  @BeforeEach
  void setUp() {
    store = new InMemoryWarehouseStore();
    useCase = new ReplaceWarehouseUseCase(store, RESOLVER);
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
  void archivesTheCurrentWarehouseAndCreatesTheNewOneWithTheSameCode() {
    Warehouse current = store.add("MWH.023", "TILBURG-001", 30, 27);
    Warehouse replacement = request("MWH.023", "TILBURG-001", 35, 27);

    useCase.replace(replacement);

    assertNotNull(current.archivedAt, "old warehouse is archived, not deleted");
    assertEquals(2, store.countByCode("MWH.023"), "both records are kept as history");

    Warehouse active = store.findByBusinessUnitCode("MWH.023");
    assertSame(replacement, active);
    assertEquals(35, active.capacity);
    assertNotNull(active.createdAt);
    assertNull(active.archivedAt);
    assertEquals(1, store.getAll().size());
  }

  @Test
  void failsWhenThereIsNoActiveWarehouseToReplace() {
    assertThrows(
        WarehouseNotFoundException.class,
        () -> useCase.replace(request("MWH.404", "TILBURG-001", 30, 0)));
  }

  @Test
  void cannotReplaceAnAlreadyArchivedWarehouse() {
    Warehouse archived = store.add("MWH.023", "TILBURG-001", 30, 5);
    archived.archivedAt = java.time.LocalDateTime.now();

    assertThrows(
        WarehouseNotFoundException.class,
        () -> useCase.replace(request("MWH.023", "TILBURG-001", 30, 5)));
  }

  @Test
  void rejectsNewCapacityThatCannotAccommodateTheCurrentStock() {
    Warehouse current = store.add("MWH.023", "TILBURG-001", 30, 27);

    var e =
        assertThrows(
            WarehouseValidationException.class,
            () -> useCase.replace(request("MWH.023", "TILBURG-001", 20, 27)));

    assertNull(current.archivedAt, "nothing changed");
    assertEquals(1, store.records.size());
    assertEquals(true, e.getMessage().contains("accommodate"));
  }

  @Test
  void rejectsStockThatDoesNotMatchTheCurrentStock() {
    Warehouse current = store.add("MWH.023", "TILBURG-001", 30, 27);

    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.replace(request("MWH.023", "TILBURG-001", 35, 20)));
    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.replace(request("MWH.023", "TILBURG-001", 35, 30)));

    assertNull(current.archivedAt);
    assertEquals(1, store.records.size());
  }

  @Test
  void rejectsUnknownLocation() {
    Warehouse current = store.add("MWH.023", "TILBURG-001", 30, 5);

    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.replace(request("MWH.023", "ATLANTIS-001", 30, 5)));
    assertNull(current.archivedAt);
  }

  @Test
  void theWarehouseBeingReplacedDoesNotCountAgainstItsOwnLocation() {
    // TILBURG-001 allows 1 warehouse and 40 capacity: replacing in place must still fit
    store.add("MWH.023", "TILBURG-001", 40, 10);

    useCase.replace(request("MWH.023", "TILBURG-001", 40, 10));

    assertEquals(1, store.getAll().size());
  }

  @Test
  void rejectsMovingToALocationThatIsFull() {
    store.add("MWH.023", "AMSTERDAM-001", 30, 5);
    store.add("MWH.050", "TILBURG-001", 10, 0); // TILBURG-001 is full (max 1)

    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.replace(request("MWH.023", "TILBURG-001", 30, 5)));
  }

  @Test
  void rejectsCapacityBeyondWhatIsLeftAtTheLocation() {
    store.add("MWH.023", "AMSTERDAM-001", 30, 5);
    store.add("MWH.050", "AMSTERDAM-001", 60, 0); // 40 left once MWH.023 is out of the picture

    assertThrows(
        WarehouseValidationException.class,
        () -> useCase.replace(request("MWH.023", "AMSTERDAM-001", 41, 5)));

    useCase.replace(request("MWH.023", "AMSTERDAM-001", 40, 5));
    assertEquals(2, store.getAll().size());
  }
}
