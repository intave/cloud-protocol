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
import com.google.gson.stream.JsonWriter;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class ServerboundBroadcast extends AttestedJsonPacket<Serverbound> {
	private TextComponent message = new TextComponent();
	private final List<String> requiredPermissions = new ArrayList<>();

	@Override
	public boolean flushImmediately() {
		return true;
	}

	public ServerboundBroadcast() {
		super(Direction.SERVERBOUND, "BROADCAST", "1");
	}

	public ServerboundBroadcast(TextComponent message, List<String> requiredPermissions) {
		this();
		this.message = Objects.requireNonNull(message, "message");
		Objects.requireNonNull(requiredPermissions, "requiredPermissions");
		for (String permission : requiredPermissions) {
			this.requiredPermissions.add(Objects.requireNonNull(permission, "requiredPermissions entry"));
		}
	}

	@Override
	public void serializeAttested(JsonWriter writer) {
		try {
			writer.beginObject();
			writer.name("message").value(ComponentSerializer.toString(message));
			writer.name("requiredPermissions").beginArray();
			for (String permission : requiredPermissions) {
				writer.value(permission);
			}
			writer.endArray();
			writer.endObject();
		} catch (IOException e) {
			throw new IllegalStateException("Unable to serialize broadcast packet", e);
		}
	}

	@Override
	public void deserializeAttested(JsonReader reader) {
		try {
			TextComponent decodedMessage = new TextComponent();
			List<String> decodedPermissions = new ArrayList<>();
			reader.beginObject();
			while (reader.hasNext()) {
				String name = reader.nextName();
				if (name.equals("message")) {
					BaseComponent[] parsed = ComponentSerializer.parse(reader.nextString());
					if (parsed.length != 1 || !(parsed[0] instanceof TextComponent)) {
						throw new IllegalStateException("Expected a TextComponent for the broadcast message");
					}
					decodedMessage = (TextComponent) parsed[0];
				} else if (name.equals("requiredPermissions")) {
					reader.beginArray();
					while (reader.hasNext()) {
						decodedPermissions.add(reader.nextString());
					}
					reader.endArray();
				} else {
					reader.skipValue();
				}
			}
			reader.endObject();
			message = decodedMessage;
			requiredPermissions.clear();
			requiredPermissions.addAll(decodedPermissions);
		} catch (IOException e) {
			throw new IllegalStateException("Unable to deserialize broadcast packet", e);
		}
	}

	public TextComponent message() {
		return message;
	}

	public List<String> requiredPermissions() {
		return requiredPermissions;
	}
}
