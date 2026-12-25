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
import ac.intave.cloud.protocol.Identity;
import ac.intave.cloud.protocol.listener.Clientbound;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

/** Structured reply to the issuing server's console. Addresses belong only in uploads. */
public final class ClientboundPlayerBanResult extends BinaryPacket<Clientbound> {
  private enum Payload { NONE, BAN, TARGET }

  public enum Status {
    BANNED(Payload.BAN),
    BANNED_WITH_IP(Payload.BAN),
    LISTED(Payload.BAN),
    LIST_CONTINUATION(Payload.BAN),
    EMPTY(Payload.NONE),
    UNBANNED(Payload.TARGET),
    NOT_FOUND(Payload.TARGET),
    MULTIPLE_ACCOUNTS(Payload.TARGET),
    MULTIPLE_BANS(Payload.TARGET),
    PLAYER_OFFLINE(Payload.NONE),
    MISSING_UUID(Payload.NONE);

    private final Payload payload;

    Status(Payload payload) {
      this.payload = payload;
    }
  }

  private Status status;
  private Ban ban;
  private String target;

  public ClientboundPlayerBanResult() {
    super(Direction.CLIENTBOUND, "PLAYER_BAN_RESULT", "2");
  }

  public ClientboundPlayerBanResult(Status status) {
    this(status, null, null);
  }

  public ClientboundPlayerBanResult(Status status, Ban ban) {
    this(status, ban, null);
  }

  public ClientboundPlayerBanResult(Status status, String target) {
    this(status, null, target);
  }

  private ClientboundPlayerBanResult(Status status, Ban ban, String target) {
    this();
    this.status = status;
    this.ban = ban;
    this.target = target;
    validate();
  }

  private void validate() {
    if (status == null || (status.payload == Payload.BAN) != (ban != null)
        || (status.payload == Payload.TARGET) != (target != null)) {
      throw new IllegalArgumentException("Invalid ban result payload");
    }
    if (target != null && !ServerboundPlayerInfoRequest.validName(target)) {
      throw new IllegalArgumentException("Invalid unban target");
    }
    if (ban == null) return;
    if (status == Status.LIST_CONTINUATION && ban.players().size() < 2) {
      throw new IllegalArgumentException("Missing inherited entries");
    }
    for (Identity player : ban.players()) {
      if (player.address() != null) throw new IllegalArgumentException("Ban replies must not contain addresses");
    }
  }

  @Override
  public void serialize(DataOutput out) {
    validate();
    try {
      out.writeUTF(status.name());
      if (ban != null) ban.serialize(out);
      if (target != null) out.writeUTF(target);
    } catch (IOException failure) {
      throw new IllegalStateException("Unable to serialize ban result", failure);
    }
  }

  @Override
  public void deserialize(DataInput in) {
    try {
      status = Status.valueOf(in.readUTF());
      ban = status.payload == Payload.BAN ? Ban.from(in) : null;
      target = status.payload == Payload.TARGET ? in.readUTF() : null;
      validate();
    } catch (IOException failure) {
      throw new IllegalStateException("Unable to deserialize ban result", failure);
    }
  }

  public Status status() { return status; }
  public Ban ban() { return ban; }
  public String target() { return target; }
}
