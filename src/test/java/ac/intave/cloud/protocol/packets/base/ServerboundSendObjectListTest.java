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

import ac.intave.cloud.protocol.listener.Serverbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.BINARY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundSendObjectListTest extends PacketSerializationTest {
  private static final String FIRST_KEY = "configuration/checks.bin";
  private static final String SECOND_KEY = "configuration/messages.bin";

  @Override
  protected PacketFixture fixture() {
    byte[] payload = binaryPayload(output -> {
      writeUuid(output, REQUEST_UUID);
      output.writeInt(2);
      output.writeUTF(FIRST_KEY);
      output.writeUTF(SECOND_KEY);
    });
    return fixture(
      SERVERBOUND, "SEND_OBJECT_LIST", "1", BINARY, payload,
      packet -> {
        ServerboundSendObjectList list = (ServerboundSendObjectList) packet;
        assertEquals(REQUEST_UUID, list.requestId());
        assertEquals(Arrays.asList(FIRST_KEY, SECOND_KEY), list.keys());
      }
    );
  }

  @Test
  void dispatchesToSendObjectListListener() {
    ServerboundSendObjectList list = new ServerboundSendObjectList(
      REQUEST_UUID,
      Arrays.asList(FIRST_KEY, SECOND_KEY)
    );
    AtomicReference<ServerboundSendObjectList> dispatched = new AtomicReference<>();

    list.accept(new Serverbound() {
      @Override
      public void onSendObjectList(ServerboundSendObjectList packet) {
        dispatched.set(packet);
      }
    });

    assertSame(list, dispatched.get());
  }
}
