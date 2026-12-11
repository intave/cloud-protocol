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
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerStoreSet;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.StringReader;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class ServerboundPlayerStoreSetTest extends PacketSerializationTest {
  private static final long PLAYER_ID = 4_294_967_296L;

  @Override
  protected PacketFixture fixture() {
    String content = "{\"playerId\":" + PLAYER_ID + ",\"key\":\"settings\","
      + "\"value\":{\"flags\":[true,null]}}";
    return fixture(SERVERBOUND, "STORE_SET_REQUEST", "1", JSON, attestedJsonPayload(content), packet -> {
      ServerboundPlayerStoreSet set = (ServerboundPlayerStoreSet) packet;
      assertAttestation(packet);
      assertEquals(PLAYER_ID, set.playerId());
      assertEquals("settings", set.key());
      assertEquals("[true,null]", set.value().getAsJsonArray("flags").toString());
    });
  }

  @Test
  void rejectsMissingValueEvenWithAPreviousValue() {
    ServerboundPlayerStoreSet packet =
      new ServerboundPlayerStoreSet(PLAYER_ID, "settings", new JsonObject());
    JsonReader reader = new JsonReader(new StringReader("{\"playerId\":" + PLAYER_ID + ",\"key\":\"settings\"}"));
    assertThrows(IllegalStateException.class, () -> packet.deserializeAttested(reader));
  }

  @Test
  void rejectsEnvelopeWithoutContent() {
    JsonReader reader = new JsonReader(new StringReader("{\"attestation\":{\"requestId\":\"" + REQUEST_ID
      + "\",\"idempotencyToken\":\"" + IDEMPOTENCY_TOKEN + "\"}}"));
    assertThrows(IllegalStateException.class, () -> new ServerboundPlayerStoreSet().deserialize(reader));
  }

  @ParameterizedTest
  @ValueSource(strings = {"null", "[]", "\"text\"", "0", "false"})
  void rejectsNonObjectBeforeConsumingValue(String value) throws IOException {
    JsonReader reader = new JsonReader(new StringReader("{\"value\":" + value + "}"));
    assertThrows(IllegalStateException.class, () -> new ServerboundPlayerStoreSet().deserializeAttested(reader));
    assertNotEquals(JsonToken.END_OBJECT, reader.peek());
  }

  @Test
  void dispatchesToTypedListener() {
    ServerboundPlayerStoreSet set = new ServerboundPlayerStoreSet(PLAYER_ID, "settings", new JsonObject());
    AtomicReference<ServerboundPlayerStoreSet> received = new AtomicReference<>();
    set.accept(new Serverbound() {
      @Override
      public void onSetPlayerStore(ServerboundPlayerStoreSet packet) {
        received.set(packet);
      }
    });
    assertSame(set, received.get());
  }
}
