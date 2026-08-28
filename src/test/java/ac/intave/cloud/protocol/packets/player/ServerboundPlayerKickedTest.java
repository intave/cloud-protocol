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

final class ServerboundPlayerKickedTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      SERVERBOUND,
      "PLAYER_KICKED",
      "1",
      JSON,
      attestedJsonPayload(
        "{\"playerId\":42,\"reason\":\"Cloud moderation\","
          + "\"requestUuid\":\"" + REQUEST_UUID + "\"}"
      ),
      packet -> {
        ServerboundPlayerKicked kicked = (ServerboundPlayerKicked) packet;
        assertAttestation(packet);
        assertEquals(42L, kicked.playerId());
        assertEquals("Cloud moderation", kicked.reason());
        assertEquals(REQUEST_UUID, kicked.requestUuid());
      }
    );
  }

  @Test
  void dispatchesToPlayerKickedListener() {
    ServerboundPlayerKicked kicked =
      new ServerboundPlayerKicked(42L, "Cloud moderation", REQUEST_UUID);
    AtomicReference<ServerboundPlayerKicked> dispatched = new AtomicReference<>();

    kicked.accept(new Serverbound() {
      @Override
      public void onPlayerKicked(ServerboundPlayerKicked packet) {
        dispatched.set(packet);
      }
    });

    assertSame(kicked, dispatched.get());
  }
}
