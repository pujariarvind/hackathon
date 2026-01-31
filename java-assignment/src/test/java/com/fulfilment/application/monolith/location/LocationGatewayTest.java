package com.fulfilment.application.monolith.location;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

class LocationGatewayTest {

  private LocationGateway locationGateway;

  @BeforeEach
  void setUp() {
    locationGateway = new LocationGateway();
  }

  @Test
  void shouldReturnCorrectLocationWhenIdentifierExists() {
    // given
    String identifier = "ZWOLLE-001";

    // when
    Location location = locationGateway.resolveByIdentifier(identifier);

    // then
    assertNotNull(location);
    assertEquals("ZWOLLE-001", location.identification);
    assertEquals(1, location.maxNumberOfWarehouses);
    assertEquals(40, location.maxCapacity);
  }

  @Test
  void shouldBeCaseInsensitive() {
    // given
    String identifier = "zwolle-001";

    // when
    Location location = locationGateway.resolveByIdentifier(identifier);

    // then
    assertNotNull(location);
    assertEquals("ZWOLLE-001", location.identification);
  }

  @Test
  void shouldThrowExceptionWhenLocationDoesNotExist() {
    // given
    String invalidIdentifier = "UNKNOWN-999";

    // when & then
    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> locationGateway.resolveByIdentifier(invalidIdentifier)
    );

    assertTrue(exception.getMessage()
            .contains("Location not found for identifier"));
  }
}