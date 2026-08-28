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

public final class ClientboundIncidentIdResponse extends JsonPacket<Clientbound> {
  private String incidentId;
  private UUID requestUuid;

  public ClientboundIncidentIdResponse() {
    super(Direction.CLIENTBOUND, "INCIDENT_ID_RESPONSE", "1");
  }

  public ClientboundIncidentIdResponse(String incidentId, UUID requestUuid) {
    this();
    this.incidentId = validateIncidentId(incidentId);
    this.requestUuid = requestUuid;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("incidentId").value(incidentId);
      writer.name("requestUuid").value(requestUuid.toString());
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize incident ID response packet", exception);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "incidentId":
            incidentId = validateIncidentId(reader.nextString());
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
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize incident ID response packet", exception);
    }
  }

  public String incidentId() {
    return incidentId;
  }

  public UUID requestUuid() {
    return requestUuid;
  }

  private static String validateIncidentId(String incidentId) {
    if (incidentId == null || incidentId.length() < 8 || incidentId.length() > 12) {
      throw new IllegalArgumentException("Incident ID must be between 8 and 12 characters long");
    }
    return incidentId;
  }
}
