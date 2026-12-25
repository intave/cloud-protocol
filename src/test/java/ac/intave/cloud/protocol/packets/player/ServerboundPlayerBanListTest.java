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

final class ServerboundPlayerBanListTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(SERVERBOUND, "PLAYER_BAN_LIST", "1", JSON, attestedJsonPayload("{}"), packet -> {
      assertAttestation(packet);
      assertTrue(packet instanceof ServerboundPlayerBanList);
    });
  }

  @Test
  void rejectsAnExplicitLicense() {
    JsonReader reader = new JsonReader(new StringReader("{\"licenseId\":8}"));
    assertThrows(IllegalStateException.class, () -> new ServerboundPlayerBanList().deserializeAttested(reader));
  }

  @Test
  void dispatchesBanList() {
    AtomicReference<ServerboundPlayerBanList> result = new AtomicReference<>();
    ServerboundPlayerBanList request = new ServerboundPlayerBanList();
    request.accept(new Serverbound() {
      @Override public void onPlayerBanList(ServerboundPlayerBanList packet) { result.set(packet); }
    });
    assertSame(request, result.get());
  }
}
