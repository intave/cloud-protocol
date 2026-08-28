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

import ac.intave.cloud.protocol.BinaryPacket;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.listener.Serverbound;

import java.io.DataInput;
import java.io.DataOutput;
import java.nio.ByteBuffer;
import java.util.UUID;

public final class ServerboundSendObject extends BinaryPacket<Serverbound> {
  public static final int MAX_CHUNK_BYTES = 64 * 1024;

  private UUID requestId;
  private int chunkIndex;
  private boolean lastChunk;
  private ByteBuffer data;

  public ServerboundSendObject() {
    super(Direction.SERVERBOUND, "SEND_OBJECT", "1");
  }

  public ServerboundSendObject(UUID requestId, ByteBuffer data) {
    this(requestId, 0, true, data);
  }

  public ServerboundSendObject(
    UUID requestId,
    int chunkIndex,
    boolean lastChunk,
    ByteBuffer data
  ) {
    this();
    this.requestId = requestId;
    this.chunkIndex = chunkIndex;
    this.lastChunk = lastChunk;
    this.data = data;
    validate();
  }

  public ServerboundSendObject(ByteBuffer data, UUID requestId) {
    this(requestId, data);
  }

  @Override
  public void serialize(DataOutput output) {
    try {
      if (requestId == null) {
        throw new IllegalArgumentException("requestId must not be null");
      }
      if (data == null) {
        throw new IllegalArgumentException("data must not be null");
      }
      output.writeLong(requestId.getMostSignificantBits());
      output.writeLong(requestId.getLeastSignificantBits());
      output.writeInt(chunkIndex);
      output.writeBoolean(lastChunk);
      ByteBuffer readable = data.duplicate();
      int size = readable.remaining();
      validateChunkSize(size);
      output.writeInt(size);
      if (readable.hasArray()) {
        output.write(
          readable.array(),
          readable.arrayOffset() + readable.position(),
          size
        );
      } else {
        byte[] bytes = new byte[size];
        readable.get(bytes);
        output.write(bytes);
      }
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize send object packet", exception);
    }
  }

  @Override
  public void deserialize(DataInput input) {
    try {
      requestId = new UUID(input.readLong(), input.readLong());
      chunkIndex = input.readInt();
      lastChunk = input.readBoolean();
      int size = input.readInt();
      validateChunkSize(size);
      byte[] bytes = new byte[size];
      input.readFully(bytes);
      data = ByteBuffer.wrap(bytes);
      validate();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize send object packet", exception);
    }
  }

  public UUID requestId() {
    return requestId;
  }

  public UUID requestUuid() {
    return requestId;
  }

  public int chunkIndex() {
    return chunkIndex;
  }

  public boolean lastChunk() {
    return lastChunk;
  }

  public ByteBuffer data() {
    return data;
  }

  private void validate() {
    if (requestId == null) {
      throw new IllegalArgumentException("requestId must not be null");
    }
    if (chunkIndex < 0) {
      throw new IllegalArgumentException("chunkIndex must not be negative");
    }
    if (data == null) {
      throw new IllegalArgumentException("data must not be null");
    }
    validateChunkSize(data.remaining());
  }

  private static void validateChunkSize(int size) {
    if (size < 0 || size > MAX_CHUNK_BYTES) {
      throw new IllegalArgumentException(
        "object chunk size must be between 0 and " + MAX_CHUNK_BYTES + " bytes"
      );
    }
  }
}
