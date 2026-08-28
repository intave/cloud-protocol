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

package ac.intave.cloud.protocol.packets.sampling;

import ac.intave.cloud.protocol.BinaryPacket;
import ac.intave.cloud.protocol.listener.Serverbound;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.UUID;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;

public final class ServerboundPassPhysicsRecording extends BinaryPacket<Serverbound> {
	public static final int MAX_CHUNK_BYTES = 64 * 1024;
	private static final int MAX_CHUNK_COUNT = 4096;

	private long playerId;
	private UUID recordingId;
	private int frameCount;
	private int clientProtocolVersion;
	private String serverVersion;
	private String reason;
	private String details;
	private double addedViolationPoints;
	private double violationLevelAfter;
	private int chunkIndex;
	private int chunkCount;
	private byte[] data;

	public ServerboundPassPhysicsRecording() {
		super(SERVERBOUND, "PASS_PHYSICS_RECORDING", "1");
	}

	public ServerboundPassPhysicsRecording(
		long playerId,
		UUID recordingId,
		int frameCount,
		int clientProtocolVersion,
		String serverVersion,
		String reason,
		String details,
		double addedViolationPoints,
		double violationLevelAfter,
		int chunkIndex,
		int chunkCount,
		byte[] data
	) {
		this();
		this.playerId = playerId;
		this.recordingId = recordingId;
		this.frameCount = frameCount;
		this.clientProtocolVersion = clientProtocolVersion;
		this.serverVersion = serverVersion;
		this.reason = reason;
		this.details = details;
		this.addedViolationPoints = addedViolationPoints;
		this.violationLevelAfter = violationLevelAfter;
		this.chunkIndex = chunkIndex;
		this.chunkCount = chunkCount;
		this.data = data.clone();
	}

	@Override
	public void serialize(DataOutput output) {
		try {
			output.writeLong(playerId);
			writeUuid(output, recordingId);
			output.writeInt(frameCount);
			output.writeInt(clientProtocolVersion);
			output.writeUTF(serverVersion);
			output.writeUTF(reason);
			output.writeUTF(details);
			output.writeDouble(addedViolationPoints);
			output.writeDouble(violationLevelAfter);
			output.writeInt(chunkIndex);
			output.writeInt(chunkCount);
			output.writeInt(data.length);
			output.write(data);
		} catch (Exception exception) {
			throw new IllegalStateException("Unable to serialize physics recording packet", exception);
		}
	}

	@Override
	public void deserialize(DataInput input) {
		try {
			playerId = input.readLong();
			recordingId = readUuid(input);
			frameCount = input.readInt();
			clientProtocolVersion = input.readInt();
			serverVersion = input.readUTF();
			reason = input.readUTF();
			details = input.readUTF();
			addedViolationPoints = input.readDouble();
			violationLevelAfter = input.readDouble();
			chunkIndex = input.readInt();
			chunkCount = input.readInt();
			if (chunkCount <= 0 || chunkCount > MAX_CHUNK_COUNT) {
				throw new IllegalStateException("Invalid physics recording chunk count " + chunkCount);
			}
			if (chunkIndex < 0 || chunkIndex >= chunkCount) {
				throw new IllegalStateException(
					"Invalid physics recording chunk index " + chunkIndex + "/" + chunkCount
				);
			}
			int size = input.readInt();
			if (size < 0 || size > MAX_CHUNK_BYTES) {
				throw new IllegalStateException("Invalid physics recording chunk size " + size);
			}
			data = new byte[size];
			input.readFully(data);
		} catch (Exception exception) {
			throw new IllegalStateException("Unable to deserialize physics recording packet", exception);
		}
	}

	private static void writeUuid(DataOutput output, UUID uuid) throws Exception {
		output.writeLong(uuid.getMostSignificantBits());
		output.writeLong(uuid.getLeastSignificantBits());
	}

	private static UUID readUuid(DataInput input) throws Exception {
		return new UUID(input.readLong(), input.readLong());
	}

	public long playerId() {
		return playerId;
	}

	@Deprecated
	public long id() {
		return playerId;
	}

	public UUID recordingId() {
		return recordingId;
	}

	public int frameCount() {
		return frameCount;
	}

	public int clientProtocolVersion() {
		return clientProtocolVersion;
	}

	public String serverVersion() {
		return serverVersion;
	}

	public String reason() {
		return reason;
	}

	public String details() {
		return details;
	}

	public double addedViolationPoints() {
		return addedViolationPoints;
	}

	public double violationLevelAfter() {
		return violationLevelAfter;
	}

	public int chunkIndex() {
		return chunkIndex;
	}

	public int chunkCount() {
		return chunkCount;
	}

	public byte[] data() {
		return data.clone();
	}
}
