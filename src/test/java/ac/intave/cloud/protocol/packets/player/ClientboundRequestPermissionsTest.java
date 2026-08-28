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

package ac.intave.cloud.protocol.packets.player;

import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ClientboundRequestPermissionsTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "REQUEST_PERMISSIONS",
      "1",
      JSON,
      jsonPayload(
        "{\"playerId\":42,\"requestUuid\":\"" + REQUEST_UUID + "\"}"
      ),
      packet -> {
        ClientboundRequestPermissions request =
          (ClientboundRequestPermissions) packet;
        assertEquals(42L, request.playerId());
        assertEquals(REQUEST_UUID, request.requestUuid());
      }
    );
  }

  @Test
  void dispatchesToRequestPermissionsListener() {
    ClientboundRequestPermissions request =
      new ClientboundRequestPermissions(42L, REQUEST_UUID);
    AtomicReference<ClientboundRequestPermissions> dispatched =
      new AtomicReference<>();

    request.accept(new Clientbound() {
      @Override
      public void onRequestPermissions(ClientboundRequestPermissions packet) {
        dispatched.set(packet);
      }
    });

    assertSame(request, dispatched.get());
  }
}
