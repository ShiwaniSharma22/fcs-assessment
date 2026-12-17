package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/warehouse")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface WarehouseResource {

    @GET
    List<Warehouse> listAllWarehousesUnits();

    @POST
    Warehouse createANewWarehouseUnit(@NotNull @Valid Warehouse data);

    @GET
    @Path("/{businessUnitCode}")
    Warehouse getAWarehouseUnitByID(@PathParam("businessUnitCode") String id);

    @DELETE
    @Path("/{businessUnitCode}")
    void archiveAWarehouseUnitByID(
            @PathParam("businessUnitCode") String id);

    @PUT
    @Path("/{businessUnitCode}")
    Warehouse replaceTheCurrentActiveWarehouse(
            @PathParam("businessUnitCode") String businessUnitCode,
            @NotNull @Valid Warehouse data);}
