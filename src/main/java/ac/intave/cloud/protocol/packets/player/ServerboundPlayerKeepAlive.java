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
import ac.intave.cloud.protocol.listener.Serverbound;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;

public final class ServerboundPlayerKeepAlive extends BinaryPacket<Serverbound> {
  private long playerId;

  public ServerboundPlayerKeepAlive() {
    super(SERVERBOUND, "PLAYER_KEEP_ALIVE", "1");
  }

  public ServerboundPlayerKeepAlive(long playerId) {
    this();
    this.playerId = playerId;
  }

  @Override
  public void serialize(DataOutput buffer) {
    try {
      buffer.writeLong(playerId);
    } catch (IOException exception) {
      throw new IllegalStateException(
        "Unable to serialize player keep-alive packet",
        exception
      );
    }
  }

  @Override
  public void deserialize(DataInput buffer) {
    try {
      playerId = buffer.readLong();
    } catch (IOException exception) {
      throw new IllegalStateException(
        "Unable to deserialize player keep-alive packet",
        exception
      );
    }
  }

  public long playerId() {
    return playerId;
  }
}
