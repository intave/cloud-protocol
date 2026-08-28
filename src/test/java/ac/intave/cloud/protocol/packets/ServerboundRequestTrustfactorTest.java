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

import ac.intave.cloud.protocol.listener.Serverbound;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundRequestTrustfactorTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      SERVERBOUND,
      "REQUEST_TRUSTFACTOR",
      "1",
      JSON,
      attestedJsonPayload("{\"playerId\":42}"),
      packet -> {
        assertAttestation(packet);
        ServerboundRequestTrustfactor request =
          (ServerboundRequestTrustfactor) packet;
        assertEquals(42L, request.playerId());
      }
    );
  }

  @Test
  void dispatchesToRequestTrustfactorListener() {
    ServerboundRequestTrustfactor request =
      new ServerboundRequestTrustfactor(42L);
    AtomicReference<ServerboundRequestTrustfactor> dispatched =
      new AtomicReference<>();

    request.accept(new Serverbound() {
      @Override
      public void onRequestTrustfactor(ServerboundRequestTrustfactor packet) {
        dispatched.set(packet);
      }
    });

    assertSame(request, dispatched.get());
  }
}
