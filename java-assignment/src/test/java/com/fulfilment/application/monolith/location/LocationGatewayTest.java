package com.fulfilment.application.monolith.location;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class LocationGatewayTest {

  @Test
  @DisplayName("Given an existing location identifier, When resolving the location, Then return the matching location")
  public void testWhenResolveExistingLocationShouldReturn() {
    // given
     LocationGateway locationGateway = new LocationGateway();

    // when
     Location location = locationGateway.resolveByIdentifier("ZWOLLE-001");

    // then
     assertEquals(location.identification, "ZWOLLE-001");
  }

    @Test
    @DisplayName("Given a non-existing location identifier, When resolving the location, Then throw IllegalArgumentException")
    public void testWhenResolveUnknownLocationShouldThrowException() {
      // given
         LocationGateway locationGateway = new LocationGateway();

        assertThrows(
                IllegalArgumentException.class,
                () -> locationGateway.resolveByIdentifier("UNKNOWN-001")
        );
    }
}
