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

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.*;

final class ServerboundMetadataUpdateTest extends PacketSerializationTest {
  private static final long PLAYER_ID = 4_294_967_296L;

  @Override
  protected PacketFixture fixture() {
    byte[] payload = attestedJsonPayload(
      "{\"playerId\":" + PLAYER_ID + ",\"clientBrand\":\"Fäbric\",\"language\":\"de_de\"}"
    );
    return fixture(SERVERBOUND, "METADATA_UPDATE", "1", JSON, payload, packet -> {
      assertAttestation(packet);
      ServerboundMetadataUpdate update = (ServerboundMetadataUpdate) packet;
      assertEquals(PLAYER_ID, update.playerId());
      assertEquals("Fäbric", update.clientBrand());
      assertEquals("de_de", update.language());
    });
  }

  @Test
  void serializesUnreportedValuesAsUnknown() {
    ServerboundMetadataUpdate packet = new ServerboundMetadataUpdate(PLAYER_ID, null, null);
    packet.setIdempotencyToken(IDEMPOTENCY_TOKEN);
    packet.setRequestId(REQUEST_ID);
    assertArrayEquals(
      attestedJsonPayload("{\"playerId\":" + PLAYER_ID + ",\"clientBrand\":\"Unknown\",\"language\":\"Unknown\"}"),
      binaryPayload(packet::serialize)
    );
  }

  @Test
  void ignoresUnknownFieldsAndAcceptsReorderedFields() {
    byte[] payload = attestedJsonPayload(
      "{\"future\":[1,2],\"language\":\"ja_jp\",\"playerId\":" + PLAYER_ID + ",\"clientBrand\":\"vanilla\"}"
    );
    ServerboundMetadataUpdate packet = new ServerboundMetadataUpdate();
    packet.deserialize(new DataInputStream(new ByteArrayInputStream(payload)));
    assertEquals(PLAYER_ID, packet.playerId());
    assertEquals("vanilla", packet.clientBrand());
    assertEquals("ja_jp", packet.language());
  }

  @Test
  void dispatchesToMetadataUpdateListener() {
    ServerboundMetadataUpdate packet = new ServerboundMetadataUpdate(PLAYER_ID, "fabric", "de_de");
    AtomicReference<ServerboundMetadataUpdate> dispatched = new AtomicReference<>();
    packet.accept(new Serverbound() {
      @Override
      public void onMetadataUpdate(ServerboundMetadataUpdate update) {
        dispatched.set(update);
      }
    });
    assertSame(packet, dispatched.get());
  }
}
