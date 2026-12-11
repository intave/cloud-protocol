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

import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import ac.intave.cloud.protocol.packets.player.ClientboundPlayerStoreGive;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ClientboundPlayerStoreGiveTest extends PacketSerializationTest {
  private static final long PLAYER_ID = 4_294_967_296L;

  @Override
  protected PacketFixture fixture() {
    String content = "{\"playerId\":" + PLAYER_ID + ",\"key\":\"settings\","
      + "\"value\":{\"flags\":[true,null]}}";
    return fixture(CLIENTBOUND, "STORE_GET_RESPONSE", "1", JSON, jsonPayload(content), packet -> {
      ClientboundPlayerStoreGive give = (ClientboundPlayerStoreGive) packet;
      assertEquals(PLAYER_ID, give.playerId());
      assertEquals("settings", give.key());
      assertEquals("[true,null]", give.value().getAsJsonArray("flags").toString());
    });
  }

  @Test
  void dispatchesToTypedListener() {
    ClientboundPlayerStoreGive give = new ClientboundPlayerStoreGive(PLAYER_ID, "settings", new JsonObject());
    AtomicReference<ClientboundPlayerStoreGive> received = new AtomicReference<>();
    give.accept(new Clientbound() {
      @Override
      public void onGivePlayerStore(ClientboundPlayerStoreGive packet) {
        received.set(packet);
      }
    });
    assertSame(give, received.get());
  }

  @Test
  void roundTripsMissingEntry() {
    ClientboundPlayerStoreGive missing = new ClientboundPlayerStoreGive(PLAYER_ID, "missing", null);
    byte[] payload = binaryPayload(missing::serialize);
    ClientboundPlayerStoreGive decoded = new ClientboundPlayerStoreGive();
    decoded.deserialize(new DataInputStream(new ByteArrayInputStream(payload)));
    assertEquals(PLAYER_ID, decoded.playerId());
    assertEquals("missing", decoded.key());
    assertNull(decoded.value());
  }
}
