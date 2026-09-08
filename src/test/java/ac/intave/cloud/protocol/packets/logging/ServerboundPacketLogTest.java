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

package ac.intave.cloud.protocol.packets.logging;

import ac.intave.cloud.protocol.listener.Serverbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import ac.intave.cloud.protocol.packets.player.ServerboundPacketLog;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.BINARY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundPacketLogTest extends PacketSerializationTest {
  private static final List<String> PACKET_LOG = Arrays.asList(
    "123 --in--> POSITION {x=1.0, y=64.0, z=2.0}",
    "456 <--out-- ENTITY_VELOCITY {42, 0, 800, 0}"
  );

  @Override
  protected PacketFixture fixture() {
    byte[] payload = attestedBinaryPayload(output -> {
      output.writeLong(42L);
      output.writeInt(PACKET_LOG.size());
      for (String line : PACKET_LOG) {
        output.writeUTF(line);
      }
    });
    return fixture(
      SERVERBOUND,
      "PACKET_LOG",
      "1",
      BINARY,
      payload,
      packet -> {
        assertAttestation(packet);
        ServerboundPacketLog packetLog = (ServerboundPacketLog) packet;
        assertEquals(42L, packetLog.playerId());
        assertEquals(PACKET_LOG, packetLog.packetLog());
      }
    );
  }

  @Test
  void dispatchesToPacketLogListener() {
    ServerboundPacketLog packetLog = new ServerboundPacketLog(42L, PACKET_LOG);
    AtomicReference<ServerboundPacketLog> dispatched = new AtomicReference<>();

    packetLog.accept(new Serverbound() {
      @Override
      public void onPacketLog(ServerboundPacketLog packet) {
        dispatched.set(packet);
      }
    });

    assertSame(packetLog, dispatched.get());
  }

  @Test
  void copiesPacketLogConstructorArgument() {
    List<String> lines = new ArrayList<>(PACKET_LOG);
    ServerboundPacketLog packetLog = new ServerboundPacketLog(42L, lines);

    lines.clear();

    assertEquals(PACKET_LOG, packetLog.packetLog());
  }
}
