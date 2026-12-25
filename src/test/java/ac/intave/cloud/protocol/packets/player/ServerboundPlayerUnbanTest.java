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
import com.google.gson.stream.JsonReader;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.*;

final class ServerboundPlayerUnbanTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(SERVERBOUND, "PLAYER_UNBAN", "1", JSON, attestedJsonPayload("{\"target\":\"Alice\"}"), packet -> {
      assertAttestation(packet);
      assertEquals("Alice", ((ServerboundPlayerUnban) packet).target());
    });
  }

  @Test
  void requiresAnOfflineNameOrUuid() {
    assertEquals(PLAYER_UUID.toString(), new ServerboundPlayerUnban(PLAYER_UUID.toString()).target());
    assertThrows(IllegalArgumentException.class, () -> new ServerboundPlayerUnban(""));
    for (String invalid : new String[] {"{}", "{\"playerId\":7}", "{\"target\":\"bad name\"}"}) {
      assertThrows(IllegalArgumentException.class,
        () -> new ServerboundPlayerUnban().deserializeAttested(new JsonReader(new StringReader(invalid))));
    }
  }

  @Test
  void dispatchesUnban() {
    AtomicReference<ServerboundPlayerUnban> result = new AtomicReference<>();
    ServerboundPlayerUnban request = new ServerboundPlayerUnban("Alice");
    request.accept(new Serverbound() {
      @Override public void onPlayerUnban(ServerboundPlayerUnban packet) { result.set(packet); }
    });
    assertSame(request, result.get());
  }
}
