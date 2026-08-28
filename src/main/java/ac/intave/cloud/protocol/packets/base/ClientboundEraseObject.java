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

public final class ClientboundEraseObject extends BinaryPacket<Clientbound> {
  private String key;

  public ClientboundEraseObject() {
    super(Direction.CLIENTBOUND, "ERASE_OBJECT", "1");
  }

  public ClientboundEraseObject(String key) {
    this();
    this.key = key;
  }

  @Override
  public void serialize(DataOutput output) {
    try {
      if (key == null) {
        throw new IllegalArgumentException("key must not be null");
      }
      output.writeUTF(key);
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize erase object packet", exception);
    }
  }

  @Override
  public void deserialize(DataInput input) {
    try {
      key = input.readUTF();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize erase object packet", exception);
    }
  }

  public String key() {
    return key;
  }
}
