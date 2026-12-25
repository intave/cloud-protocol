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

import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.player.violation.ViolationHistorySession;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class ClientboundViolationHistoryResponse extends JsonPacket<Clientbound> {
	private long playerId;
	private List<ViolationHistorySession> sessions = new ArrayList<>();
	private UUID requestUuid;

	@Override
	public boolean flushImmediately() {
		return true;
	}

	public ClientboundViolationHistoryResponse() {
		super(Direction.CLIENTBOUND, "VIOLATION_HISTORY_RESPONSE", "1");
	}

	public ClientboundViolationHistoryResponse(long playerId, List<ViolationHistorySession> sessions, UUID requestUuid) {
		this();
		this.playerId = playerId;
		this.sessions.addAll(sessions);
		this.requestUuid = requestUuid;
	}

	@Override
	public void serialize(JsonWriter writer) {
		try {
			writer.beginObject();
			writer.name("playerId").value(playerId);
			writer.name("sessions");
			writer.beginArray();
			for (ViolationHistorySession session : sessions) {
				session.serialize(writer);
			}
			writer.endArray();
			writer.name("requestUuid").value(requestUuid.toString());
			writer.endObject();
		} catch (IOException exception) {
			throw new IllegalStateException("Unable to serialize violation history response packet", exception);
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
					case "sessions":
						sessions = new ArrayList<>();
						reader.beginArray();
						while (reader.hasNext()) {
							sessions.add(ViolationHistorySession.deserialize(reader));
						}
						reader.endArray();
						break;
					case "requestUuid":
						requestUuid = UUID.fromString(reader.nextString());
						break;
					default:
						reader.skipValue();
						break;
				}
			}
			reader.endObject();
		} catch (IOException exception) {
			throw new IllegalStateException("Unable to deserialize violation history response packet", exception);
		}
	}

	public long playerId() {
		return playerId;
	}

	public List<ViolationHistorySession> sessions() {
		return sessions;
	}

	public UUID requestUuid() {
		return requestUuid;
	}
}
