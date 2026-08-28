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

import ac.intave.cloud.protocol.listener.Serverbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundRequestPlaytimeTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = attestedJsonPayload(
      "{\"playerId\":42,\"requestUuid\":\"" + REQUEST_UUID + "\"}"
    );
    return fixture(
      SERVERBOUND, "REQUEST_PLAYTIME", "1", JSON, payload,
      packet -> {
        assertAttestation(packet);
        ServerboundRequestPlaytime request =
          (ServerboundRequestPlaytime) packet;
        assertEquals(42L, request.playerId());
        assertEquals(REQUEST_UUID, request.requestUuid());
      }
    );
  }

  @Test
  void dispatchesToRequestPlaytimeListener() {
    ServerboundRequestPlaytime request =
      new ServerboundRequestPlaytime(42L, REQUEST_UUID);
    AtomicReference<ServerboundRequestPlaytime> dispatched =
      new AtomicReference<>();

    request.accept(new Serverbound() {
      @Override
      public void onRequestPlaytime(ServerboundRequestPlaytime packet) {
        dispatched.set(packet);
      }
    });

    assertSame(request, dispatched.get());
  }
}
