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
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;

import java.io.IOException;

public final class ClientboundSendActionbar extends JsonPacket<Clientbound> {
	private long playerId;
	private TextComponent line;

	public ClientboundSendActionbar() {
		super(Direction.CLIENTBOUND, "PLAYER_ACTIONBAR", "1");
	}

	public ClientboundSendActionbar(long playerId, TextComponent line) {
		this();
		this.playerId = playerId;
		this.line = line;
	}

	@Override
	public void serialize(JsonWriter writer) {
		try {
			writer.beginObject();
			writer.name("playerId").value(playerId);
			writer.name("line").value(ComponentSerializer.toString(line));
			writer.endObject();
		} catch (IOException e) {
			throw new RuntimeException(e);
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
					case "line":
						BaseComponent baseComponent = ComponentSerializer.parse(reader.nextString())[0];
						if (baseComponent instanceof TextComponent) {
							line = (TextComponent) baseComponent;
						} else {
							throw new IllegalStateException("Expected TextComponent but got " + baseComponent.getClass().getSimpleName());
						}
						break;
					default:
						reader.skipValue();
						break;
				}
			}
			reader.endObject();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public long playerId() {
		return playerId;
	}

	public TextComponent line() {
		return line;
	}
}
