
package com.fulfilment.application.monolith.stores;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Path("store")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StoreResource {

  @Inject
  StoreService storeService;

  @GET
  public List<Store> get() {
    log.info("Received request to fetch all stores");
    return storeService.get();
  }

  @GET
  @Path("{id}")
  public Store getSingle(@PathParam("id") Long id) {
    log.info("Received request to fetch store with id: {}", id);
    return storeService.getSingle(id);
  }

  @POST
  public Response create(Store store) {
    log.info("Received request to create store");

    Store createdStore = storeService.create(store);

    return Response.status(Response.Status.CREATED)
            .entity(createdStore)
            .build();
  }

  @PUT
  @Path("{id}")
  public Store update(
          @PathParam("id") Long id,
          Store updatedStore) {

    log.info("Received request to update store with id: {}", id);
    return storeService.update(id, updatedStore);
  }

  @PATCH
  @Path("{id}")
  public Store patch(
          @PathParam("id") Long id,
          JsonNode updatedStore) {

    log.info("Received request to partially update store with id: {}", id);
    return storeService.patch(id, updatedStore);
  }

  @DELETE
  @Path("{id}")
  public Response delete(@PathParam("id") Long id) {
    log.info("Received request to delete store with id: {}", id);

    storeService.delete(id);

    return Response.noContent().build();
  }
}
