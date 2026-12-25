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

final class ServerboundPlayerBanTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] data = attestedJsonPayload("{\"playerId\":4294967296,\"durationSeconds\":3600}");
    return fixture(SERVERBOUND, "PLAYER_BAN", "1", JSON, data, packet -> {
      assertAttestation(packet);
      ServerboundPlayerBan ban = (ServerboundPlayerBan) packet;
      assertEquals(4294967296L, ban.playerId());
      assertEquals(3600, ban.durationSeconds());
    });
  }

  @Test
  void requiresTheLiveIdAndPositiveDuration() {
    assertThrows(IllegalArgumentException.class, () -> new ServerboundPlayerBan(-1, 60));
    assertThrows(IllegalArgumentException.class, () -> new ServerboundPlayerBan(7, 0));
    for (String invalid : new String[] {
      "{\"target\":\"Alice\",\"durationSeconds\":10}",
      "{\"playerId\":7,\"durationSeconds\":-1}",
      "{\"playerId\":7,\"durationSeconds\":10,\"licenseId\":8}",
      "{\"playerId\":7}", "{\"durationSeconds\":10}", "{}"
    }) {
      assertThrows(IllegalArgumentException.class,
        () -> new ServerboundPlayerBan().deserializeAttested(new JsonReader(new StringReader(invalid))));
    }
  }

  @Test
  void dispatchesBan() {
    AtomicReference<ServerboundPlayerBan> result = new AtomicReference<>();
    ServerboundPlayerBan request = new ServerboundPlayerBan(42, 60);
    request.accept(new Serverbound() {
      @Override public void onPlayerBan(ServerboundPlayerBan packet) { result.set(packet); }
    });
    assertSame(request, result.get());
  }
}
