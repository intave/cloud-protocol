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

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.BINARY;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ClientboundPutObjectTest extends PacketSerializationTest {
  private static final String KEY = "configuration/checks.bin";
  private static final byte[] DATA = {1, 2, 3, 4};

  @Override
  protected PacketFixture fixture() {
    byte[] payload = binaryPayload(output -> {
      writeUuid(output, REQUEST_UUID);
      output.writeUTF(KEY);
      output.writeInt(1);
      output.writeBoolean(true);
      output.writeInt(DATA.length);
      output.write(DATA);
    });
    return fixture(
      CLIENTBOUND, "PUT_OBJECT", "1", BINARY, payload,
      packet -> {
        ClientboundPutObject put = (ClientboundPutObject) packet;
        assertEquals(REQUEST_UUID, put.requestId());
        assertEquals(KEY, put.key());
        assertEquals(1, put.chunkIndex());
        assertTrue(put.lastChunk());
        assertArrayEquals(DATA, put.data().array());
      }
    );
  }

  @Test
  void dispatchesToPutObjectListener() {
    ClientboundPutObject put =
      new ClientboundPutObject(REQUEST_UUID, KEY, ByteBuffer.wrap(DATA));
    AtomicReference<ClientboundPutObject> dispatched = new AtomicReference<>();

    put.accept(new Clientbound() {
      @Override
      public void onPutObject(ClientboundPutObject packet) {
        dispatched.set(packet);
      }
    });

    assertSame(put, dispatched.get());
  }

  @Test
  void serializesOnlyRemainingDirectBufferBytes() throws Exception {
    ByteBuffer data = ByteBuffer.allocateDirect(6);
    data.put(new byte[]{9, 1, 2, 3, 4, 8});
    data.position(1);
    data.limit(5);
    ClientboundPutObject put =
      new ClientboundPutObject(REQUEST_UUID, KEY, data);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();

    put.serialize(new DataOutputStream(bytes));

    assertEquals(1, data.position());
    assertArrayEquals(
      binaryPayload(output -> {
        writeUuid(output, REQUEST_UUID);
        output.writeUTF(KEY);
        output.writeInt(0);
        output.writeBoolean(true);
        output.writeInt(DATA.length);
        output.write(DATA);
      }),
      bytes.toByteArray()
    );
  }

  @Test
  void supportsNonFinalChunks() {
    ClientboundPutObject put = new ClientboundPutObject(
      REQUEST_UUID,
      KEY,
      3,
      false,
      ByteBuffer.wrap(DATA)
    );

    assertEquals(3, put.chunkIndex());
    assertFalse(put.lastChunk());
  }

  @Test
  void rejectsInvalidChunks() {
    assertThrows(
      IllegalArgumentException.class,
      () -> new ClientboundPutObject(
        REQUEST_UUID,
        KEY,
        -1,
        false,
        ByteBuffer.wrap(DATA)
      )
    );
    assertThrows(
      IllegalArgumentException.class,
      () -> new ClientboundPutObject(
        REQUEST_UUID,
        KEY,
        0,
        true,
        ByteBuffer.allocate(ClientboundPutObject.MAX_CHUNK_BYTES + 1)
      )
    );
  }
}
