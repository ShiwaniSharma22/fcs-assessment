package com.fulfilment.application.monolith.products;

import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Path("product")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class ProductResource {

  @Inject
  ProductRepository productRepository;

  @GET
  public List<Product> get() {
    log.debug("Fetching all products");
    return productRepository.listAll(Sort.by("name"));
  }

  @GET
  @Path("{id}")
  public Product getSingle(@PathParam("id") Long id) {
    log.debug("Fetching product with ID: {}", id);

    Product entity = productRepository.findById(id);

    if (entity == null) {
      log.warn("Product not found with ID: {}", id);
      throw new WebApplicationException("Product with id of " + id + " does not exist.", 404);
    }

    return entity;
  }

  @POST
  @Transactional
  public Response create(Product product) {
    if (product.id != null) {
      log.warn("Cannot create product: ID was supplied in the request");
      throw new WebApplicationException("Id was invalidly set on request.", 422);
    }

    log.info("Creating product: {}", product.name);

    productRepository.persist(product);

    log.info("Successfully created product: {}", product.name);
    return Response.ok(product).status(201).build();
  }

  @PUT
  @Path("{id}")
  @Transactional
  public Product update(@PathParam("id") Long id, Product product) {
    if (product.name == null || product.name.isBlank()) {
      log.warn("Cannot update product {}: product name is missing", id);
      throw new WebApplicationException("Product Name was not set on request.", 422);
    }

    log.info("Updating product with ID: {}", id);

    Product entity = productRepository.findById(id);

    if (entity == null) {
      log.warn("Cannot update product: ID {} not found", id);
      throw new WebApplicationException("Product with id of " + id + " does not exist.", 404);
    }

    entity.name = product.name;
    entity.description = product.description;
    entity.price = product.price;
    entity.stock = product.stock;

    productRepository.persist(entity);

    log.info("Successfully updated product with ID: {}", id);
    return entity;
  }

  @DELETE
  @Path("{id}")
  @Transactional
  public Response delete(@PathParam("id") Long id) {
    log.info("Deleting product with ID: {}", id);

    Product entity = productRepository.findById(id);

    if (entity == null) {
      log.warn("Cannot delete product: ID {} not found", id);
      throw new WebApplicationException("Product with id of " + id + " does not exist.", 404);
    }

    productRepository.delete(entity);

    log.info("Successfully deleted product with ID: {}", id);
    return Response.status(204).build();
  }
}