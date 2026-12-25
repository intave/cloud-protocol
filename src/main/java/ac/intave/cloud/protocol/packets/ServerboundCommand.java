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

package ac.intave.cloud.protocol.packets;

import ac.intave.cloud.protocol.BinaryPacket;
import ac.intave.cloud.protocol.listener.Serverbound;

import java.io.DataInput;
import java.io.DataOutput;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;

public final class ServerboundCommand extends BinaryPacket<Serverbound> {
  private long playerId;
  private String command;

  @Override
  public boolean flushImmediately() {
    return true;
  }

  public ServerboundCommand() {
    super(SERVERBOUND, "COMMAND", "2");
  }

  public ServerboundCommand(long playerId, String command) {
    this();
    this.playerId = playerId;
    this.command = command;
  }

  @Override
  public void serialize(DataOutput output) {
    try {
      output.writeLong(playerId);
      output.writeUTF(command);
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize command packet", exception);
    }
  }

  @Override
  public void deserialize(DataInput input) {
    try {
      playerId = input.readLong();
      command = input.readUTF();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize command packet", exception);
    }
  }

  public String command() {
    return command;
  }

  public long playerId() {
    return playerId;
  }
}
