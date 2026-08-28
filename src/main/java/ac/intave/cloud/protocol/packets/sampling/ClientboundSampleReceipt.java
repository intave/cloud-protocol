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

import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.listener.Clientbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.util.*;

public final class ClientboundSampleReceipt extends JsonPacket<Clientbound> {
	public static final int MAX_MISSING_SUB_INDEXES = 4_096;
	public static final int MAX_RECEIVE_WINDOW = 65_535;
	public static final int MAX_REASON_LENGTH = 512;

	private long playerId;
	private UUID transmissionId;
	private ReceiptStatus status;
	private long acknowledgedThrough = -1;
	private List<Long> missingSubIndexes = new ArrayList<>();
	private int receiveWindow;
	private long retryAfterMillis;
	private String reason;

	public ClientboundSampleReceipt() {
		super(Direction.CLIENTBOUND, "SAMPLE_RECEIPT", "1");
	}

	public ClientboundSampleReceipt(long playerId, UUID transmissionId, ReceiptStatus status, long acknowledgedThrough, Collection<Long> missingSubIndexes, int receiveWindow, long retryAfterMillis, String reason) {
		this();
		this.playerId = playerId;
		this.transmissionId = transmissionId;
		this.status = status;
		this.acknowledgedThrough = acknowledgedThrough;
		this.missingSubIndexes = validateMissingSubIndexes(missingSubIndexes);
		this.receiveWindow = receiveWindow;
		this.retryAfterMillis = retryAfterMillis;
		this.reason = reason;
		validate();
	}

	@Override
	public void serialize(JsonWriter writer) {
		try {
			validate();
			writer.beginObject();
			writer.name("playerId").value(playerId);
			writer.name("transmissionId").value(transmissionId.toString());
			writer.name("status").value(status.name());
			writer.name("acknowledgedThrough").value(acknowledgedThrough);
			writer.name("missingSubIndexes");
			writer.beginArray();
			for (Long missingSubIndex : missingSubIndexes) {
				writer.value(missingSubIndex);
			}
			writer.endArray();
			writer.name("receiveWindow").value(receiveWindow);
			writer.name("retryAfterMillis").value(retryAfterMillis);
			if (reason != null) {
				writer.name("reason").value(reason);
			}
			writer.endObject();
		} catch (Exception exception) {
			throw new IllegalStateException("Unable to serialize sample receipt packet", exception);
		}
	}

	@Override
	public void deserialize(JsonReader reader) {
		try {
			reader.beginObject();
			while (reader.hasNext()) {
				switch (reader.nextName()) {
					case "playerId":
						playerId = reader.nextLong();
						break;
					case "transmissionId":
						transmissionId = UUID.fromString(reader.nextString());
						break;
					case "status":
						status = ReceiptStatus.valueOf(reader.nextString());
						break;
					case "acknowledgedThrough":
						acknowledgedThrough = reader.nextLong();
						break;
					case "missingSubIndexes":
						missingSubIndexes = new ArrayList<>();
						reader.beginArray();
						while (reader.hasNext()) {
							missingSubIndexes.add(reader.nextLong());
						}
						reader.endArray();
						break;
					case "receiveWindow":
						receiveWindow = reader.nextInt();
						break;
					case "retryAfterMillis":
						retryAfterMillis = reader.nextLong();
						break;
					case "reason":
						if (reader.peek() == JsonToken.NULL) {
							reader.nextNull();
							reason = null;
						} else {
							reason = reader.nextString();
						}
						break;
					default:
						reader.skipValue();
						break;
				}
			}
			reader.endObject();
			validate();
		} catch (Exception exception) {
			throw new IllegalStateException("Unable to deserialize sample receipt packet", exception);
		}
	}

	public long playerId() {
		return playerId;
	}

	public UUID transmissionId() {
		return transmissionId;
	}

	public ReceiptStatus status() {
		return status;
	}

	public long acknowledgedThrough() {
		return acknowledgedThrough;
	}

	public List<Long> missingSubIndexes() {
		return missingSubIndexes;
	}

	public int receiveWindow() {
		return receiveWindow;
	}

	public long retryAfterMillis() {
		return retryAfterMillis;
	}

	public String reason() {
		return reason;
	}

	private void validate() {
		if (transmissionId == null) {
			throw new IllegalArgumentException("transmissionId must not be null");
		}
		if (status == null) {
			throw new IllegalArgumentException("status must not be null");
		}
		if (acknowledgedThrough < -1) {
			throw new IllegalArgumentException("acknowledgedThrough must be at least -1");
		}
		missingSubIndexes = validateMissingSubIndexes(missingSubIndexes);
		if (receiveWindow < 0 || receiveWindow > MAX_RECEIVE_WINDOW) {
			throw new IllegalArgumentException("receiveWindow must be between 0 and " + MAX_RECEIVE_WINDOW);
		}
		if (retryAfterMillis < 0) {
			throw new IllegalArgumentException("retryAfterMillis must not be negative");
		}
		if (reason != null && reason.length() > MAX_REASON_LENGTH) {
			throw new IllegalArgumentException("reason must not exceed " + MAX_REASON_LENGTH + " characters");
		}
	}

	private static List<Long> validateMissingSubIndexes(Collection<Long> missingSubIndexes) {
		if (missingSubIndexes == null) {
			throw new IllegalArgumentException("missingSubIndexes must not be null");
		}
		if (missingSubIndexes.size() > MAX_MISSING_SUB_INDEXES) {
			throw new IllegalArgumentException("A sample receipt supports at most " + MAX_MISSING_SUB_INDEXES + " missing sub-indexes");
		}

		List<Long> validated = new ArrayList<>(missingSubIndexes.size());
		Set<Long> distinct = new HashSet<>();
		for (Long missingSubIndex : missingSubIndexes) {
			if (missingSubIndex == null || missingSubIndex < 0) {
				throw new IllegalArgumentException("Missing sample sub-indexes must not be negative");
			}
			if (!distinct.add(missingSubIndex)) {
				throw new IllegalArgumentException("Duplicate missing sample sub-index: " + missingSubIndex);
			}
			validated.add(missingSubIndex);
		}
		return validated;
	}

	public enum ReceiptStatus {
		CHUNK_ACCEPTED, COMPLETED, MISSING_CHUNKS, REJECTED, THROTTLED
	}
}
