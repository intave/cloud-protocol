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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class ServerboundSendObjectList extends BinaryPacket<Serverbound> {
  public static final int MAX_OBJECT_KEYS = 1_000_000;

  private UUID requestId;
  private List<String> keys = new ArrayList<>();

  public ServerboundSendObjectList() {
    super(Direction.SERVERBOUND, "SEND_OBJECT_LIST", "1");
  }

  public ServerboundSendObjectList(UUID requestId, Collection<String> keys) {
    this();
    this.requestId = requestId;
    this.keys.addAll(keys);
    validate();
  }

  public ServerboundSendObjectList(Collection<String> keys, UUID requestId) {
    this(requestId, keys);
  }

  @Override
  public void serialize(DataOutput output) {
    try {
      validate();
      output.writeLong(requestId.getMostSignificantBits());
      output.writeLong(requestId.getLeastSignificantBits());
      output.writeInt(keys.size());
      for (String key : keys) {
        output.writeUTF(key);
      }
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize object list packet", exception);
    }
  }

  @Override
  public void deserialize(DataInput input) {
    try {
      requestId = new UUID(input.readLong(), input.readLong());
      int size = input.readInt();
      validateKeyCount(size);
      keys = new ArrayList<>(size);
      for (int index = 0; index < size; index++) {
        keys.add(input.readUTF());
      }
      validate();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize object list packet", exception);
    }
  }

  public UUID requestId() {
    return requestId;
  }

  public UUID requestUuid() {
    return requestId;
  }

  public List<String> keys() {
    return keys;
  }

  private void validate() {
    if (requestId == null) {
      throw new IllegalArgumentException("requestId must not be null");
    }
    if (keys == null) {
      throw new IllegalArgumentException("keys must not be null");
    }
    validateKeyCount(keys.size());
    for (String key : keys) {
      if (key == null) {
        throw new IllegalArgumentException("keys must not contain null");
      }
    }
  }

  private static void validateKeyCount(int size) {
    if (size < 0 || size > MAX_OBJECT_KEYS) {
      throw new IllegalArgumentException(
        "object key count must be between 0 and " + MAX_OBJECT_KEYS
      );
    }
  }
}
