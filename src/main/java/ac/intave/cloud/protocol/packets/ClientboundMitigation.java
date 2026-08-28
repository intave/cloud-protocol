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

package ac.intave.cloud.protocol.packets;

import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.listener.Clientbound;
import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;

public final class ClientboundMitigation extends JsonPacket<Clientbound> {
  private long playerId;
  private String mitigationName;
  private long durationMillis;
  private JsonObject properties = new JsonObject();

  public ClientboundMitigation() {
    super(CLIENTBOUND, "MITIGATION", "1");
  }

  public ClientboundMitigation(
    long playerId,
    String mitigationName,
    long durationMillis,
    JsonObject properties
  ) {
    this();
    this.playerId = playerId;
    this.mitigationName = mitigationName;
    this.durationMillis = durationMillis;
    this.properties = properties;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("name").value(mitigationName);
      writer.name("durationMillis").value(durationMillis);
      writer.name("properties");
      Streams.write(properties, writer);
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize mitigation request packet", exception);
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
          case "name":
            mitigationName = reader.nextString();
            break;
          case "durationMillis":
            durationMillis = reader.nextLong();
            break;
          case "properties":
            properties = Streams.parse(reader).getAsJsonObject();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize mitigation request packet", exception);
    }
  }

  public String mitigationName() {
    return mitigationName;
  }

  public long playerId() {
    return playerId;
  }

  public long durationMillis() {
    return durationMillis;
  }

  public JsonObject properties() {
    return properties;
  }
}
