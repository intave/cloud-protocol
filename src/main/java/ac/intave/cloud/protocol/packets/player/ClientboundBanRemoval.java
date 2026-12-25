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

package ac.intave.cloud.protocol.packets.player;

import ac.intave.cloud.protocol.BinaryPacket;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.listener.Clientbound;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.UUID;

public final class ClientboundBanRemoval extends BinaryPacket<Clientbound> {
  private long revision;
  private UUID id;

  @Override
  public boolean flushImmediately() {
    return true;
  }

  public ClientboundBanRemoval() {
    super(Direction.CLIENTBOUND, "BAN_REMOVAL", "1");
  }

  public ClientboundBanRemoval(long revision, UUID id) {
    this();
    set(revision, id);
  }

  private void set(long revision, UUID id) {
    if (revision <= 0 || id == null) {
      throw new IllegalArgumentException("Invalid ban removal");
    }
    this.revision = revision;
    this.id = id;
  }

  public long revision() { return revision; }
  public UUID id() { return id; }

  @Override
  public void serialize(DataOutput out) {
    try {
      out.writeLong(revision);
      out.writeLong(id.getMostSignificantBits());
      out.writeLong(id.getLeastSignificantBits());
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void deserialize(DataInput in) {
    try {
      set(in.readLong(), new UUID(in.readLong(), in.readLong()));
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}
