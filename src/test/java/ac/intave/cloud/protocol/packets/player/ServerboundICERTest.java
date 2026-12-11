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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundICERTest extends PacketSerializationTest {
  private static final long PLAYER_ID = 4_294_967_296L;
  private static final String CONTENT = "{\"playerId\":4294967296,\"rawCommand\":\"warn %player%\","
    + "\"command\":\"warn CloudPlayer\",\"check\":\"Movement.Speed\",\"threshold\":\"10.5\"}";

  @Override
  protected PacketFixture fixture() {
    return fixture(SERVERBOUND, "ICER", "1", JSON, attestedJsonPayload(CONTENT), packet -> {
      ServerboundICER report = (ServerboundICER) packet;
      assertAttestation(report);
      assertEquals(PLAYER_ID, report.playerId());
      assertEquals("warn %player%", report.rawCommand());
      assertEquals("warn CloudPlayer", report.command());
      assertEquals("Movement.Speed", report.check());
      assertEquals("10.5", report.threshold());
    });
  }

  @Test
  void serializesConstructedReport() {
    ServerboundICER report = new ServerboundICER(PLAYER_ID, "warn %player%", "warn CloudPlayer", "Movement.Speed", "10.5");
    report.setRequestId(REQUEST_ID);
    report.setIdempotencyToken(IDEMPOTENCY_TOKEN);

    assertArrayEquals(attestedJsonPayload(CONTENT), binaryPayload(report::serialize));
  }

  @Test
  void roundTripsNullableFields() {
    ServerboundICER outgoing = new ServerboundICER(PLAYER_ID, null, "warn CloudPlayer", null, null);
    outgoing.setRequestId(REQUEST_ID);
    outgoing.setIdempotencyToken(IDEMPOTENCY_TOKEN);

    byte[] payload = binaryPayload(outgoing::serialize);
    ServerboundICER incoming = new ServerboundICER();
    incoming.deserialize(new DataInputStream(new ByteArrayInputStream(payload)));

    assertAttestation(incoming);
    assertEquals(PLAYER_ID, incoming.playerId());
    assertNull(incoming.rawCommand());
    assertEquals("warn CloudPlayer", incoming.command());
    assertNull(incoming.check());
    assertNull(incoming.threshold());
  }

  @Test
  void dispatchesToICERListener() {
    ServerboundICER report = new ServerboundICER();
    AtomicReference<ServerboundICER> received = new AtomicReference<>();
    report.accept(new Serverbound() {
      @Override
      public void onICER(ServerboundICER packet) {
        received.set(packet);
      }
    });
    assertSame(report, received.get());
  }
}
