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

import ac.intave.cloud.protocol.AttestedJsonPacket;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.listener.Serverbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

// Intave Command Execution Report (ICER)
public final class ServerboundICER extends AttestedJsonPacket<Serverbound> {
	private long playerId;
	private String rawCommand;
	private String command;
	private String check;
	private String threshold;

	@Override
	public boolean flushImmediately() {
		return true;
	}

	public ServerboundICER() {
		super(Direction.SERVERBOUND, "ICER", "1");
	}

	public ServerboundICER(long playerId, String rawCommand, String command, String check, String threshold) {
		this();
		this.playerId = playerId;
		this.rawCommand = rawCommand;
		this.command = command;
		this.check = check;
		this.threshold = threshold;
	}

	@Override
	public void serializeAttested(JsonWriter writer) {
		try {
			writer.beginObject();
			writer.name("playerId").value(playerId);
			writer.name("rawCommand").value(rawCommand);
			writer.name("command").value(command);
			writer.name("check").value(check);
			writer.name("threshold").value(threshold);
			writer.endObject();
		} catch (Exception e) {
			throw new IllegalStateException("Unable to serialize ICER packet", e);
		}
	}

	@Override
	public void deserializeAttested(JsonReader reader) {
		try {
			reader.beginObject();
			while (reader.hasNext()) {
				switch (reader.nextName()) {
					case "playerId":
						playerId = reader.nextLong();
						break;
					case "rawCommand":
						rawCommand = readNullableString(reader);
						break;
					case "command":
						command = readNullableString(reader);
						break;
					case "check":
						check = readNullableString(reader);
						break;
					case "threshold":
						threshold = readNullableString(reader);
						break;
					default:
						reader.skipValue();
						break;
				}
			}
			reader.endObject();
		} catch (Exception e) {
			throw new IllegalStateException("Unable to deserialize ICER packet", e);
		}
	}

	public long playerId() {
		return playerId;
	}

	public String rawCommand() {
		return rawCommand;
	}

	public String command() {
		return command;
	}

	public String check() {
		return check;
	}

	public String threshold() {
		return threshold;
	}

	private static String readNullableString(JsonReader reader) throws IOException {
		if (reader.peek() == JsonToken.NULL) {
			reader.nextNull();
			return null;
		}
		return reader.nextString();
	}
}
