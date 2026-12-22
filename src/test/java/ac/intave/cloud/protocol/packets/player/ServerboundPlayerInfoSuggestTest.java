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

final class ServerboundPlayerInfoSuggestTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = jsonPayload("{\"playerId\":42,\"requestUuid\":\"" + REQUEST_UUID + "\",\"prefix\":\"Ali\"}");
    return fixture(SERVERBOUND, "PLAYER_INFO_SUGGEST", "1", JSON, payload, packet -> {
      ServerboundPlayerInfoSuggest search = (ServerboundPlayerInfoSuggest) packet;
      assertEquals(42, search.playerId());
      assertEquals(REQUEST_UUID, search.requestUuid());
      assertEquals("Ali", search.prefix());
    });
  }

  @Test
  void dispatchesToListener() {
    ServerboundPlayerInfoSuggest search = new ServerboundPlayerInfoSuggest();
    AtomicReference<ServerboundPlayerInfoSuggest> result = new AtomicReference<>();
    search.accept(new Serverbound() {
      @Override public void onPlayerInfoSuggest(ServerboundPlayerInfoSuggest packet) {
        result.set(packet);
      }
    });
    assertSame(search, result.get());
  }
}
