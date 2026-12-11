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
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.Objects;

public final class ClientboundPlayerStoreGive extends JsonPacket<Clientbound> {
  private long playerId;
  private String key;
  private JsonObject value;

  public ClientboundPlayerStoreGive() {
    super(Direction.CLIENTBOUND, "STORE_GET_RESPONSE", "1");
  }

  public ClientboundPlayerStoreGive(long playerId, String key, JsonObject value) {
    this();
    this.playerId = playerId;
    this.key = Objects.requireNonNull(key, "key");
    this.value = value;
  }

  @Override
  public void serialize(JsonWriter writer) {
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
  public void deserialize(JsonReader reader) {
    try {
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
            JsonElement element = Streams.parse(reader);
            value = element.isJsonNull() ? null : element.getAsJsonObject();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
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

  /** Returns the stored object, or null if the key has no entry. */
  public JsonObject value() {
    return value;
  }
}
