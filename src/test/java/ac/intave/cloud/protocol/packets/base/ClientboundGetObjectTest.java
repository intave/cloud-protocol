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

final class ClientboundGetObjectTest extends PacketSerializationTest {
  private static final String KEY = "configuration/checks.bin";

  @Override
  protected PacketFixture fixture() {
    byte[] payload = binaryPayload(output -> {
      writeUuid(output, REQUEST_UUID);
      output.writeUTF(KEY);
    });
    return fixture(
      CLIENTBOUND, "GET_OBJECT", "1", BINARY, payload,
      packet -> {
        ClientboundGetObject get = (ClientboundGetObject) packet;
        assertEquals(REQUEST_UUID, get.requestId());
        assertEquals(KEY, get.key());
      }
    );
  }

  @Test
  void dispatchesToGetObjectListener() {
    ClientboundGetObject get = new ClientboundGetObject(REQUEST_UUID, KEY);
    AtomicReference<ClientboundGetObject> dispatched = new AtomicReference<>();

    get.accept(new Clientbound() {
      @Override
      public void onGetObject(ClientboundGetObject packet) {
        dispatched.set(packet);
      }
    });

    assertSame(get, dispatched.get());
  }
}
