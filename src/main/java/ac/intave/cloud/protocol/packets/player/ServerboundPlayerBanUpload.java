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

import ac.intave.cloud.protocol.AttestedBinaryPacket;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.listener.Serverbound;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A batch of active bans recorded during a connection outage. The connection supplies the license. */
public final class ServerboundPlayerBanUpload extends AttestedBinaryPacket<Serverbound> {
  public static final int MAX_PLAYERS = Ban.MAX_PLAYERS;

  private List<Ban> bans;

  public ServerboundPlayerBanUpload() {
    super(Direction.SERVERBOUND, "PLAYER_BAN_UPLOAD", "1");
  }

  public ServerboundPlayerBanUpload(List<Ban> bans) {
    this();
    checkCount(bans.size());
    int total = 0;
    for (Ban ban : bans) {
      total += ban.players().size();
      checkCount(total);
    }
    this.bans = Collections.unmodifiableList(new ArrayList<>(bans));
  }

  public List<Ban> bans() { return bans; }

  private static void checkCount(int count) {
    if (count < 1 || count > MAX_PLAYERS) throw new IllegalArgumentException("Invalid offline ban batch size");
  }

  @Override
  public void serializeAttested(DataOutput out) {
    try {
      out.writeShort(bans.size());
      for (Ban ban : bans) ban.serialize(out);
    } catch (IOException failure) {
      throw new IllegalStateException(failure);
    }
  }

  @Override
  public void deserializeAttested(DataInput in) {
    try {
      int count = in.readUnsignedShort();
      checkCount(count);
      List<Ban> decoded = new ArrayList<>(count);
      int remaining = MAX_PLAYERS;
      for (int i = 0; i < count; i++) {
        Ban ban = Ban.from(in, remaining);
        remaining -= ban.players().size();
        decoded.add(ban);
      }
      bans = Collections.unmodifiableList(decoded);
    } catch (IOException failure) {
      throw new IllegalStateException(failure);
    }
  }
}
