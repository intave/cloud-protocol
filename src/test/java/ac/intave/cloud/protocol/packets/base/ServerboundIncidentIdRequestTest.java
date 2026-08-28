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

import ac.intave.cloud.protocol.listener.Serverbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundIncidentIdRequestTest extends PacketSerializationTest {
  private static final UUID INCIDENT_REQUEST_UUID =
    UUID.fromString("bbbbbbbb-cccc-dddd-eeee-ffffffffffff");

  @Override
  protected PacketFixture fixture() {
    return fixture(
      SERVERBOUND,
      "INCIDENT_ID_REQUEST",
      "1",
      JSON,
      attestedJsonPayload(
        "{\"playerId\":42,\"requestUuid\":\"" + INCIDENT_REQUEST_UUID + "\"}"
      ),
      packet -> {
        assertAttestation(packet);
        ServerboundIncidentIdRequest request =
          (ServerboundIncidentIdRequest) packet;
        assertEquals(42L, request.playerId());
        assertEquals(INCIDENT_REQUEST_UUID, request.requestUuid());
      }
    );
  }

  @Test
  void dispatchesToIncidentIdRequestListener() {
    ServerboundIncidentIdRequest request =
      new ServerboundIncidentIdRequest(42L, INCIDENT_REQUEST_UUID);
    AtomicReference<ServerboundIncidentIdRequest> dispatched = new AtomicReference<>();

    request.accept(new Serverbound() {
      @Override
      public void onIncidentIdRequest(ServerboundIncidentIdRequest packet) {
        dispatched.set(packet);
      }
    });

    assertSame(request, dispatched.get());
  }
}
