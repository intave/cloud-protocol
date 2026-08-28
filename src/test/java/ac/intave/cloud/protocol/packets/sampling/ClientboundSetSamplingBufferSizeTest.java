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

package ac.intave.cloud.protocol.packets.sampling;

import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ClientboundSetSamplingBufferSizeTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "SET_SAMPLING_BUFFER_SIZE",
      "1",
      JSON,
      jsonPayload("{\"playerId\":42,\"bufferSize\":8192}"),
      packet -> {
        ClientboundSetSamplingBufferSize bufferSize =
          (ClientboundSetSamplingBufferSize) packet;
        assertEquals(42L, bufferSize.playerId());
        assertEquals(8192, bufferSize.bufferSize());
      }
    );
  }

  @Test
  void dispatchesToSamplingBufferSizeListener() {
    ClientboundSetSamplingBufferSize bufferSize =
      new ClientboundSetSamplingBufferSize(42L, 8192);
    AtomicReference<ClientboundSetSamplingBufferSize> dispatched =
      new AtomicReference<>();

    bufferSize.accept(new Clientbound() {
      @Override
      public void onSetSamplingBufferSize(ClientboundSetSamplingBufferSize packet) {
        dispatched.set(packet);
      }
    });

    assertSame(bufferSize, dispatched.get());
  }
}
