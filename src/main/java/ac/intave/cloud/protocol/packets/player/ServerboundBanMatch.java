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
import ac.intave.cloud.protocol.Identity;
import ac.intave.cloud.protocol.listener.Serverbound;

import java.io.DataInput;
import java.io.DataOutput;

public final class ServerboundBanMatch extends AttestedBinaryPacket<Serverbound> {
  private Identity identity;

  public ServerboundBanMatch() {
    super(Direction.SERVERBOUND, "BAN_MATCH", "1");
  }

  /** A rejected login. Monolith independently checks the active bans before linking it. */
  public ServerboundBanMatch(Identity identity) {
    this();
    set(identity);
  }

  private void set(Identity identity) {
    if (identity.id() == null || !ServerboundPlayerInfoRequest.validName(identity.name())) {
      throw new IllegalArgumentException("Invalid rejected login");
    }
    this.identity = identity;
  }

  public Identity identity() { return identity; }

  @Override
  public boolean flushImmediately() {
    return true;
  }

  @Override
  public void serializeAttested(DataOutput out) {
    identity.serialize(out);
  }

  @Override
  public void deserializeAttested(DataInput in) {
    set(Identity.from(in));
  }
}
