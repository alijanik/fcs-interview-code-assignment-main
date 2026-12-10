package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.products.ProductRepository;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * Endpoints to manage which Warehouses fulfill which Products for which Stores.
 *
 * <p>Errors are reported through {@link WebApplicationException}, which the existing JSON error
 * mappers in this application already turn into a {@code {code, error, exceptionType}} body.
 */
@Path("fulfillment")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class FulfillmentResource {

  @Inject FulfillmentRepository repository;
  @Inject FulfillmentService service;
  @Inject ProductRepository productRepository;
  @Inject WarehouseRepository warehouseRepository;

  @GET
  public List<Fulfillment> list(@QueryParam("storeId") Long storeId) {
    return storeId == null ? repository.listAll() : repository.findByStoreId(storeId);
  }

  @POST
  @Transactional
  public Response create(Fulfillment request) {
    if (request == null
        || request.storeId == null
        || request.productId == null
        || request.warehouseBusinessUnitCode == null) {
      throw new WebApplicationException(
          "storeId, productId and warehouseBusinessUnitCode are required.", 422);
    }
    if (request.id != null) {
      throw new WebApplicationException("Id was invalidly set on request.", 422);
    }

    if (Store.findById(request.storeId) == null) {
      throw new WebApplicationException(
          "Store with id of " + request.storeId + " does not exist.", 404);
    }
    if (productRepository.findById(request.productId) == null) {
      throw new WebApplicationException(
          "Product with id of " + request.productId + " does not exist.", 404);
    }
    if (warehouseRepository.findByBusinessUnitCode(request.warehouseBusinessUnitCode) == null) {
      throw new WebApplicationException(
          "No active warehouse with business unit code '"
              + request.warehouseBusinessUnitCode
              + "'.",
          404);
    }

    try {
      Fulfillment created =
          service.associate(request.storeId, request.productId, request.warehouseBusinessUnitCode);
      return Response.ok(created).status(201).build();
    } catch (FulfillmentRuleException e) {
      throw new WebApplicationException(e.getMessage(), 409);
    }
  }

  @DELETE
  @Path("{id}")
  @Transactional
  public Response delete(Long id) {
    Fulfillment entity = repository.findById(id);
    if (entity == null) {
      throw new WebApplicationException("Fulfillment with id of " + id + " does not exist.", 404);
    }
    repository.delete(entity);
    return Response.status(204).build();
  }
}
