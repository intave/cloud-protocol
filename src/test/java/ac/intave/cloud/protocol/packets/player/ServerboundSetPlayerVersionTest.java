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
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundSetPlayerVersionTest extends PacketSerializationTest {
  private static final long PLAYER_ID = 4_294_967_296L;

  @Override
  protected PacketFixture fixture() {
    byte[] payload = attestedJsonPayload(
      "{\"playerId\":" + PLAYER_ID + ",\"playerVersion\":769}"
    );
    return fixture(
      SERVERBOUND, "SET_PLAYER_VERSION", "1", JSON, payload,
      packet -> {
        assertAttestation(packet);
        ServerboundSetPlayerVersion setVersion =
          (ServerboundSetPlayerVersion) packet;
        assertEquals(PLAYER_ID, setVersion.playerId());
        assertEquals(769, setVersion.playerVersion());
      }
    );
  }

  @Test
  void serializesConstructedPacket() {
    ServerboundSetPlayerVersion packet =
      new ServerboundSetPlayerVersion(PLAYER_ID, 769);
    packet.setIdempotencyToken(IDEMPOTENCY_TOKEN);
    packet.setRequestId(REQUEST_ID);

    assertArrayEquals(
      attestedJsonPayload("{\"playerId\":" + PLAYER_ID + ",\"playerVersion\":769}"),
      binaryPayload(packet::serialize)
    );
  }

  @Test
  void ignoresUnknownFieldsAndAcceptsReorderedFields() {
    byte[] payload = attestedJsonPayload(
      "{\"future\":{\"values\":[1,2]},\"playerVersion\":769,\"playerId\":" + PLAYER_ID + "}"
    );
    ServerboundSetPlayerVersion packet = new ServerboundSetPlayerVersion();
    packet.deserialize(new DataInputStream(new ByteArrayInputStream(payload)));

    assertEquals(PLAYER_ID, packet.playerId());
    assertEquals(769, packet.playerVersion());
  }

  @Test
  void dispatchesToSetPlayerVersionListener() {
    ServerboundSetPlayerVersion setVersion =
      new ServerboundSetPlayerVersion(PLAYER_ID, 769);
    AtomicReference<ServerboundSetPlayerVersion> dispatched =
      new AtomicReference<>();

    setVersion.accept(new Serverbound() {
      @Override
      public void onSetPlayerVersion(ServerboundSetPlayerVersion packet) {
        dispatched.set(packet);
      }
    });

    assertSame(setVersion, dispatched.get());
  }
}
