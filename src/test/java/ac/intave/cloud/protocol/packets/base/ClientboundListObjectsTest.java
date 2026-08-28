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

package ac.intave.cloud.protocol.packets.base;

import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.BINARY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ClientboundListObjectsTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "LIST_OBJECTS",
      "1",
      BINARY,
      binaryPayload(output -> writeUuid(output, REQUEST_UUID)),
      packet -> assertEquals(
        REQUEST_UUID,
        ((ClientboundListObjects) packet).requestId()
      )
    );
  }

  @Test
  void dispatchesToListObjectsListener() {
    ClientboundListObjects list = new ClientboundListObjects(REQUEST_UUID);
    AtomicReference<ClientboundListObjects> dispatched = new AtomicReference<>();

    list.accept(new Clientbound() {
      @Override
      public void onListObjects(ClientboundListObjects packet) {
        dispatched.set(packet);
      }
    });

    assertSame(list, dispatched.get());
  }
}
