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

import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.BINARY;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ServerboundSendObjectTest extends PacketSerializationTest {
  private static final byte[] DATA = {1, 2, 3, 4};

  @Override
  protected PacketFixture fixture() {
    byte[] payload = binaryPayload(output -> {
      writeUuid(output, REQUEST_UUID);
      output.writeInt(1);
      output.writeBoolean(true);
      output.writeInt(DATA.length);
      output.write(DATA);
    });
    return fixture(
      SERVERBOUND, "SEND_OBJECT", "1", BINARY, payload,
      packet -> {
        ServerboundSendObject send = (ServerboundSendObject) packet;
        assertEquals(REQUEST_UUID, send.requestId());
        assertEquals(1, send.chunkIndex());
        assertTrue(send.lastChunk());
        assertArrayEquals(DATA, send.data().array());
      }
    );
  }

  @Test
  void dispatchesToSendObjectListener() {
    ServerboundSendObject send =
      new ServerboundSendObject(REQUEST_UUID, ByteBuffer.wrap(DATA));
    AtomicReference<ServerboundSendObject> dispatched = new AtomicReference<>();

    send.accept(new Serverbound() {
      @Override
      public void onSendObject(ServerboundSendObject packet) {
        dispatched.set(packet);
      }
    });

    assertSame(send, dispatched.get());
  }

  @Test
  void supportsNonFinalChunks() {
    ServerboundSendObject send = new ServerboundSendObject(
      REQUEST_UUID,
      3,
      false,
      ByteBuffer.wrap(DATA)
    );

    assertEquals(3, send.chunkIndex());
    assertEquals(false, send.lastChunk());
  }

  @Test
  void rejectsInvalidChunks() {
    assertThrows(
      IllegalArgumentException.class,
      () -> new ServerboundSendObject(
        REQUEST_UUID,
        -1,
        false,
        ByteBuffer.wrap(DATA)
      )
    );
    assertThrows(
      IllegalArgumentException.class,
      () -> new ServerboundSendObject(
        REQUEST_UUID,
        0,
        true,
        ByteBuffer.allocate(ServerboundSendObject.MAX_CHUNK_BYTES + 1)
      )
    );
  }
}
