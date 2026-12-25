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

public final class ClientboundBanUpdate extends BinaryPacket<Clientbound> {
  private long revision;
  private Ban ban;

  @Override
  public boolean flushImmediately() {
    return true;
  }

  public ClientboundBanUpdate() {
    super(Direction.CLIENTBOUND, "BAN_UPDATE", "2");
  }

  /** Parts of a family are additive until the entire ban is removed. */
  public ClientboundBanUpdate(long revision, Ban ban) {
    this();
    set(revision, ban);
  }

  private void set(long revision, Ban ban) {
    if (revision <= 0) {
      throw new IllegalArgumentException("Invalid ban revision");
    }
    ban.requirePublicIdentities();
    this.revision = revision;
    this.ban = ban;
  }

  public long revision() { return revision; }
  public Ban ban() { return ban; }

  @Override
  public void serialize(DataOutput out) {
    try {
      out.writeLong(revision);
      ban.serialize(out);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void deserialize(DataInput in) {
    try {
      set(in.readLong(), Ban.from(in));
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}
