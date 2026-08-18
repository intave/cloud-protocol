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

package ac.intave.cloud.protocol.packets;

import ac.intave.cloud.protocol.Packet;
import ac.intave.cloud.protocol.listener.Serverbound;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundViolationTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = attestedJsonPayload(
      "{\"playerId\":42,\"check\":\"physics\","
        + "\"threshold\":\"thresholds\","
        + "\"message\":\"moved incorrectly\","
        + "\"details\":\"offset=1.25\","
        + "\"addedViolationPoints\":2.5,\"currentVL\":17.75}"
    );
    return fixture(
      SERVERBOUND, "VIOLATION", "1", JSON, payload,
      packet -> {
        assertAttestation(packet);
        ServerboundViolation violation = (ServerboundViolation) packet;
        assertEquals(42L, violation.playerId());
        assertEquals("physics", violation.check());
        assertEquals("thresholds", violation.threshold());
        assertEquals("moved incorrectly", violation.message());
        assertEquals("offset=1.25", violation.details());
        assertEquals(2.5, violation.addedViolationPoints());
        assertEquals(17.75, violation.currentVL());
      }
    );
  }

  @Test
  void dispatchesToViolationListener() {
    ServerboundViolation packet = new ServerboundViolation(
      42L,
      "physics",
      "thresholds",
      "moved incorrectly",
      "offset=1.25",
      2.5,
      17.75
    );
    AtomicReference<ServerboundViolation> received = new AtomicReference<>();

    packet.accept(new Serverbound() {
      @Override
      public void onViolation(ServerboundViolation violation) {
        received.set(violation);
      }

      @Override
      public void onUncaught(Packet<?> uncaught) {
        throw new AssertionError("Violation packet was not dispatched");
      }
    });

    assertSame(packet, received.get());
  }
}
