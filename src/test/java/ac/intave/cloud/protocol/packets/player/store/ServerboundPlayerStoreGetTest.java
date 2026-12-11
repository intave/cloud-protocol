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

package ac.intave.cloud.protocol.packets.player.store;

import ac.intave.cloud.protocol.listener.Serverbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerStoreGet;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundPlayerStoreGetTest extends PacketSerializationTest {
  private static final long PLAYER_ID = 4_294_967_296L;

  @Override
  protected PacketFixture fixture() {
    String content = "{\"playerId\":" + PLAYER_ID + ",\"key\":\"settings\"}";
    return fixture(SERVERBOUND, "STORE_GET_REQUEST", "1", JSON, attestedJsonPayload(content), packet -> {
      ServerboundPlayerStoreGet get = (ServerboundPlayerStoreGet) packet;
      assertAttestation(packet);
      assertEquals(PLAYER_ID, get.playerId());
      assertEquals("settings", get.key());
    });
  }

  @Test
  void dispatchesToTypedListener() {
    ServerboundPlayerStoreGet get = new ServerboundPlayerStoreGet(PLAYER_ID, "settings");
    AtomicReference<ServerboundPlayerStoreGet> received = new AtomicReference<>();
    get.accept(new Serverbound() {
      @Override
      public void onGetPlayerStore(ServerboundPlayerStoreGet packet) {
        received.set(packet);
      }
    });
    assertSame(get, received.get());
  }
}
