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

final class ClientboundRespondPlaytimeTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = jsonPayload(
      "{\"playerId\":42,\"activeTicks\":12000,\"passiveTicks\":3000,"
        + "\"requestUuid\":\"" + REQUEST_UUID + "\"}"
    );
    return fixture(
      CLIENTBOUND, "RESPOND_PLAYTIME", "1", JSON, payload,
      packet -> {
        ClientboundRespondPlaytime response =
          (ClientboundRespondPlaytime) packet;
        assertEquals(42L, response.playerId());
        assertEquals(12_000L, response.activeTicks());
        assertEquals(3_000L, response.passiveTicks());
        assertEquals(REQUEST_UUID, response.requestUuid());
      }
    );
  }

  @Test
  void dispatchesToRespondPlaytimeListener() {
    ClientboundRespondPlaytime response =
      new ClientboundRespondPlaytime(42L, 12_000L, 3_000L, REQUEST_UUID);
    AtomicReference<ClientboundRespondPlaytime> dispatched =
      new AtomicReference<>();

    response.accept(new Clientbound() {
      @Override
      public void onRespondPlaytime(ClientboundRespondPlaytime packet) {
        dispatched.set(packet);
      }
    });

    assertSame(response, dispatched.get());
  }
}
