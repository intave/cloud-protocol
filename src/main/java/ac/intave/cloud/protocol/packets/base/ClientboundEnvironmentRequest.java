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

import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.listener.Clientbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.util.UUID;

public final class ClientboundEnvironmentRequest extends JsonPacket<Clientbound> {
  private UUID requestUuid;

  public ClientboundEnvironmentRequest() {
    super(Direction.CLIENTBOUND, "ENVIRONMENT_REQUEST", "1");
  }

  public ClientboundEnvironmentRequest(UUID requestUuid) {
    this();
    this.requestUuid = requestUuid;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("requestUuid").value(requestUuid.toString());
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize environment request packet", exception);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "requestUuid":
            requestUuid = UUID.fromString(reader.nextString());
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize environment request packet", exception);
    }
  }

  public UUID requestUuid() {
    return requestUuid;
  }
}
