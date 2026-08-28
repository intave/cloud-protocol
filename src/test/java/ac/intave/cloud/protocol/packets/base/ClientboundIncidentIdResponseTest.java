/*
 * Copyright 2026 Intave
 *
 * This software is licensed under the PolyForm Perimeter License 1.0.0.
 * You may use this software for any purpose, except for providing to
 * others any product that competes with the software.
 *
 * A copy of the license is available at:
 *   https://polyformproject.org/licenses/perimeter/1.0.0/
 */

package ac.intave.cloud.protocol.packets.base;

import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ClientboundIncidentIdResponseTest extends PacketSerializationTest {
  private static final String INCIDENT_ID = "AB12CD34EF";
  private static final UUID INCIDENT_REQUEST_UUID =
    UUID.fromString("bbbbbbbb-cccc-dddd-eeee-ffffffffffff");

  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "INCIDENT_ID_RESPONSE",
      "1",
      JSON,
      jsonPayload(
        "{\"incidentId\":\"AB12CD34EF\",\"requestUuid\":\""
          + INCIDENT_REQUEST_UUID + "\"}"
      ),
      packet -> {
        ClientboundIncidentIdResponse response =
          (ClientboundIncidentIdResponse) packet;
        assertEquals(INCIDENT_ID, response.incidentId());
        assertEquals(INCIDENT_REQUEST_UUID, response.requestUuid());
      }
    );
  }

  @Test
  void dispatchesToIncidentIdResponseListener() {
    ClientboundIncidentIdResponse response =
      new ClientboundIncidentIdResponse(INCIDENT_ID, INCIDENT_REQUEST_UUID);
    AtomicReference<ClientboundIncidentIdResponse> dispatched = new AtomicReference<>();

    response.accept(new Clientbound() {
      @Override
      public void onIncidentIdResponse(ClientboundIncidentIdResponse packet) {
        dispatched.set(packet);
      }
    });

    assertSame(response, dispatched.get());
  }

  @Test
  void rejectsIncidentIdsOutsideLengthBounds() {
    assertThrows(
      IllegalArgumentException.class,
      () -> new ClientboundIncidentIdResponse("1234567", INCIDENT_REQUEST_UUID)
    );
    assertThrows(
      IllegalArgumentException.class,
      () -> new ClientboundIncidentIdResponse("1234567890123", INCIDENT_REQUEST_UUID)
    );
  }
}
