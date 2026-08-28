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

final class ClientboundKickPlayerTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "KICK_PLAYER",
      "1",
      JSON,
      jsonPayload(
        "{\"playerId\":42,\"reason\":\"Cloud moderation\","
          + "\"requestUuid\":\"" + REQUEST_UUID + "\"}"
      ),
      packet -> {
        ClientboundKickPlayer kick = (ClientboundKickPlayer) packet;
        assertEquals(42L, kick.playerId());
        assertEquals("Cloud moderation", kick.reason());
        assertEquals(REQUEST_UUID, kick.requestUuid());
      }
    );
  }

  @Test
  void dispatchesToKickPlayerListener() {
    ClientboundKickPlayer kick =
      new ClientboundKickPlayer(42L, "Cloud moderation", REQUEST_UUID);
    AtomicReference<ClientboundKickPlayer> dispatched = new AtomicReference<>();

    kick.accept(new Clientbound() {
      @Override
      public void onKickPlayer(ClientboundKickPlayer packet) {
        dispatched.set(packet);
      }
    });

    assertSame(kick, dispatched.get());
  }
}
