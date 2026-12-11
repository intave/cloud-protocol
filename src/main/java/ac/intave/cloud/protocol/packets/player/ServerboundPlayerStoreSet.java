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
import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.Objects;

public final class ServerboundPlayerStoreSet extends AttestedJsonPacket<Serverbound> {
  private long playerId;
  private String key;
  private JsonObject value;

  public ServerboundPlayerStoreSet() {
    super(Direction.SERVERBOUND, "STORE_SET_REQUEST", "1");
  }

  public ServerboundPlayerStoreSet(long playerId, String key, JsonObject value) {
    this();
    this.playerId = playerId;
    this.key = Objects.requireNonNull(key, "key");
    this.value = Objects.requireNonNull(value, "value");
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("key").value(key);
      writer.name("value");
      Streams.write(value, writer);
      writer.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to serialize " + name(), exception);
    }
  }

  @Override
  public void deserializeAttested(JsonReader reader) {
    try {
      JsonObject decodedValue = null;
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "playerId":
            playerId = reader.nextLong();
            break;
          case "key":
            key = reader.nextString();
            break;
          case "value":
            if (reader.peek() != JsonToken.BEGIN_OBJECT) {
              throw new IllegalStateException("Player store value must be a JSON object");
            }
            decodedValue = Streams.parse(reader).getAsJsonObject();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
      if (decodedValue == null) {
        throw new IllegalStateException("Missing player store value");
      }
      value = decodedValue;
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to deserialize " + name(), exception);
    }
  }

  public long playerId() {
    return playerId;
  }

  public String key() {
    return key;
  }

  public JsonObject value() {
    return value;
  }
}
