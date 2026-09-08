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

import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class ServerboundPlayerLoginTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = attestedJsonPayload(
      "{\"identity\":{\"uuid\":\"" + PLAYER_UUID
        + "\",\"name\":\"CloudPlayer\",\"netaddr\":\"192.0.2.10\"},"
        + "\"requestedId\":42,\"playerVersion\":769,\"serverVersion\":\"1.21.4\","
        + "\"clientBrand\":\"vanilla\"}"
    );
    return fixture(
      SERVERBOUND, "PLAYER_LOGIN", "1", JSON, payload,
      packet -> {
        assertAttestation(packet);
        ServerboundPlayerLogin login = (ServerboundPlayerLogin) packet;
        assertIdentity(login.identity());
        assertEquals(42L, login.requestedId());
        assertEquals(769, login.playerVersion());
        assertEquals("1.21.4", login.serverVersion());
        assertEquals("vanilla", login.clientBrand());
      }
    );
  }

  @Test
  void usesUnknownClientBrandForLegacyPayloads() {
    byte[] payload = attestedJsonPayload(
      "{\"identity\":{\"uuid\":\"" + PLAYER_UUID
        + "\",\"name\":\"CloudPlayer\",\"netaddr\":\"192.0.2.10\"},"
        + "\"requestedId\":42,\"playerVersion\":769,\"serverVersion\":\"1.21.4\"}"
    );
    ServerboundPlayerLogin login = new ServerboundPlayerLogin();
    login.deserialize(new DataInputStream(new ByteArrayInputStream(payload)));

    assertEquals("Unknown", login.clientBrand());
  }
}
