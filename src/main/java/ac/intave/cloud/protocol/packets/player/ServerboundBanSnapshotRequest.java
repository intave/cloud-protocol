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
import ac.intave.cloud.protocol.listener.Serverbound;

import java.io.DataInput;
import java.io.DataOutput;

public final class ServerboundBanSnapshotRequest extends BinaryPacket<Serverbound> {
  @Override
  public boolean flushImmediately() {
    return true;
  }

  public ServerboundBanSnapshotRequest() {
    super(Direction.SERVERBOUND, "BAN_SNAPSHOT_REQUEST", "1");
  }

  @Override
  public void serialize(DataOutput out) {}

  @Override
  public void deserialize(DataInput in) {}
}
