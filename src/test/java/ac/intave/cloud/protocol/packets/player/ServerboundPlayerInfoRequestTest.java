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

final class ServerboundPlayerInfoRequestTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = attestedJsonPayload("{\"playerId\":42,\"query\":\"Alice\",\"targetId\":27,\"sessionId\":91}");
    return fixture(SERVERBOUND, "PLAYER_INFO_REQUEST", "1", JSON, payload, packet -> {
      assertAttestation(packet);
      ServerboundPlayerInfoRequest search = (ServerboundPlayerInfoRequest) packet;
      assertEquals(42, search.playerId());
      assertEquals("Alice", search.query());
      assertEquals(27, search.targetId());
      assertEquals(91, search.sessionId());
    });
  }

  @Test
  void dispatchesToListener() {
    ServerboundPlayerInfoRequest search = new ServerboundPlayerInfoRequest();
    AtomicReference<ServerboundPlayerInfoRequest> result = new AtomicReference<>();
    search.accept(new Serverbound() {
      @Override public void onPlayerInfoRequest(ServerboundPlayerInfoRequest packet) {
        result.set(packet);
      }
    });
    assertSame(search, result.get());
  }
}
