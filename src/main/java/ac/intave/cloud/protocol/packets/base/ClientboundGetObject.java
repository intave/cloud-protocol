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
import ac.intave.cloud.protocol.listener.Clientbound;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.UUID;

public final class ClientboundGetObject extends BinaryPacket<Clientbound> {
  private UUID requestId;
  private String key;

  public ClientboundGetObject() {
    super(Direction.CLIENTBOUND, "GET_OBJECT", "1");
  }

  public ClientboundGetObject(UUID requestId, String key) {
    this();
    this.requestId = requestId;
    this.key = key;
  }

  public ClientboundGetObject(String key, UUID requestId) {
    this(requestId, key);
  }

  @Override
  public void serialize(DataOutput output) {
    try {
      if (requestId == null) {
        throw new IllegalArgumentException("requestId must not be null");
      }
      if (key == null) {
        throw new IllegalArgumentException("key must not be null");
      }
      output.writeLong(requestId.getMostSignificantBits());
      output.writeLong(requestId.getLeastSignificantBits());
      output.writeUTF(key);
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize get object packet", exception);
    }
  }

  @Override
  public void deserialize(DataInput input) {
    try {
      requestId = new UUID(input.readLong(), input.readLong());
      key = input.readUTF();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize get object packet", exception);
    }
  }

  public UUID requestId() {
    return requestId;
  }

  public UUID requestUuid() {
    return requestId;
  }

  public String key() {
    return key;
  }
}
