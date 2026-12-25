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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ClientboundBanSnapshot extends BinaryPacket<Clientbound> {
  private long revision;
  private int part;
  private boolean last;
  private List<Ban> bans;

  @Override
  public boolean flushImmediately() {
    return last;
  }

  public ClientboundBanSnapshot() {
    super(Direction.CLIENTBOUND, "BAN_SNAPSHOT", "2");
  }

  public ClientboundBanSnapshot(long revision, int part, boolean last, List<Ban> bans) {
    this();
    set(revision, part, last, bans);
  }

  private void set(long revision, int part, boolean last, List<Ban> bans) {
    if (revision < 0 || part < 0 || bans.size() > Ban.MAX_PLAYERS || (bans.isEmpty() && !last)) {
      throw new IllegalArgumentException("Invalid ban snapshot");
    }
    int count = 0;
    for (Ban ban : bans) {
      ban.requirePublicIdentities();
      count += ban.players().size();
      if (count > Ban.MAX_PLAYERS) {
        throw new IllegalArgumentException("Oversized ban snapshot");
      }
    }
    this.revision = revision;
    this.part = part;
    this.last = last;
    this.bans = Collections.unmodifiableList(new ArrayList<>(bans));
  }

  public long revision() { return revision; }
  public int part() { return part; }
  public boolean last() { return last; }
  public List<Ban> bans() { return bans; }

  @Override
  public void serialize(DataOutput out) {
    try {
      out.writeLong(revision);
      out.writeInt(part);
      out.writeBoolean(last);
      out.writeShort(bans.size());
      for (Ban ban : bans) {
        ban.serialize(out);
      }
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void deserialize(DataInput in) {
    try {
      long revision = in.readLong();
      int part = in.readInt();
      boolean last = in.readBoolean();
      int count = in.readUnsignedShort();
      if (count > Ban.MAX_PLAYERS) {
        throw new IllegalArgumentException("Oversized ban snapshot");
      }
      List<Ban> bans = new ArrayList<>(count);
      int remaining = Ban.MAX_PLAYERS;
      for (int i = 0; i < count; i++) {
        Ban ban = Ban.from(in, remaining);
        remaining -= ban.players().size();
        bans.add(ban);
      }
      set(revision, part, last, bans);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}
