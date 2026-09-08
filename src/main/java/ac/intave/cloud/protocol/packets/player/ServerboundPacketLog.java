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
import java.util.ArrayList;
import java.util.List;

public final class ServerboundPacketLog extends AttestedBinaryPacket<Serverbound> {
	public static final int MAX_PACKET_LOG_LINES = 1_000_000;

	private long playerId;
	private List<String> packetLog = new ArrayList<>();

	public ServerboundPacketLog() {
		super(Direction.SERVERBOUND, "PACKET_LOG", "1");
	}

	public ServerboundPacketLog(long playerId, List<String> packetLog) {
		this();
		this.playerId = playerId;
		this.packetLog = copyPacketLog(packetLog);
	}

	@Override
	public void serializeAttested(DataOutput output) {
		try {
			packetLog = copyPacketLog(packetLog);
			output.writeLong(playerId);
			output.writeInt(packetLog.size());
			for (String line : packetLog) {
				output.writeUTF(line);
			}
		} catch (Exception exception) {
			throw new IllegalStateException("Unable to serialize packet log packet", exception);
		}
	}

	@Override
	public void deserializeAttested(DataInput input) {
		try {
			playerId = input.readLong();
			int lineCount = input.readInt();
			if (lineCount < 0 || lineCount > MAX_PACKET_LOG_LINES) {
				throw new IllegalArgumentException("Packet log line count must be between 0 and " + MAX_PACKET_LOG_LINES);
			}
			packetLog = new ArrayList<>(lineCount);
			for (int index = 0; index < lineCount; index++) {
				packetLog.add(input.readUTF());
			}
		} catch (Exception exception) {
			throw new IllegalStateException("Unable to deserialize packet log packet", exception);
		}
	}

	public long playerId() {
		return playerId;
	}

	public List<String> packetLog() {
		return packetLog;
	}

	private static List<String> copyPacketLog(List<String> packetLog) {
		if (packetLog == null) {
			throw new IllegalArgumentException("packetLog must not be null");
		}
		if (packetLog.size() > MAX_PACKET_LOG_LINES) {
			throw new IllegalArgumentException("A packet log supports at most " + MAX_PACKET_LOG_LINES + " lines");
		}
		List<String> copy = new ArrayList<>(packetLog.size());
		for (String line : packetLog) {
			if (line == null) {
				throw new IllegalArgumentException("Packet log lines must not be null");
			}
			copy.add(line);
		}
		return copy;
	}
}
