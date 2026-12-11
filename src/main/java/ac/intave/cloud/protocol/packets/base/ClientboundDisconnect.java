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

package ac.intave.cloud.protocol.packets.base;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.listener.Clientbound;

import static com.google.gson.stream.JsonToken.NAME;
import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;

public final class ClientboundDisconnect extends JsonPacket<Clientbound> {
  private String reason;
  private long reconnectDelayMillis;

  public ClientboundDisconnect() {
    super(CLIENTBOUND, "DISCONNECT", "1");
  }

  public ClientboundDisconnect(String reason) {
    this(reason, 0);
  }

  public ClientboundDisconnect(String reason, long reconnectDelayMillis) {
    this();
    this.reason = reason;
    this.reconnectDelayMillis = reconnectDelayMillis;
    validate();
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      validate();
      writer.beginObject();
      writer.name("reason").value(reason);
      writer.name("reconnectDelayMillis").value(reconnectDelayMillis);
      writer.endObject();
    } catch (Exception e) {
      throw new IllegalStateException("Unable to serialize disconnect packet", e);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        while (reader.peek() == NAME) {
          switch (reader.nextName()) {
            case "reason":
              reason = reader.nextString();
              break;
            case "reconnectDelayMillis":
              reconnectDelayMillis = reader.nextLong();
              break;
          }
        }
        if (reader.hasNext()) {
          reader.skipValue();
        }
      }
      reader.endObject();
      validate();
    } catch (Exception e) {
      throw new IllegalStateException("Unable to deserialize disconnect packet", e);
    }
  }

  public String reason() {
    return reason;
  }

  public long reconnectDelayMillis() {
    return reconnectDelayMillis;
  }

  private void validate() {
    if (reconnectDelayMillis < 0) {
      throw new IllegalArgumentException("reconnectDelayMillis must not be negative");
    }
  }
}
