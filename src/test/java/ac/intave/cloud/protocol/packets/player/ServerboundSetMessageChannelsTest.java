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
import java.util.Collections;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class ServerboundSetMessageChannelsTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    String content = "{\"playerId\":42,\"active\":[\"alerts\"]}";
    return fixture(SERVERBOUND, "SET_MESSAGE_CHANNELS", "1", JSON, attestedJsonPayload(content), packet -> {
      ServerboundSetMessageChannels channels = (ServerboundSetMessageChannels) packet;
      assertEquals(42L, channels.playerId());
      assertEquals(Collections.singleton("alerts"), channels.active());
    });
  }
}
