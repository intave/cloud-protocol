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

import ac.intave.cloud.protocol.AttestedJsonPacket;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.listener.Serverbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.util.UUID;

public final class ServerboundIncidentIdRequest extends AttestedJsonPacket<Serverbound> {
  private long playerId;
  private UUID requestUuid;

  public ServerboundIncidentIdRequest() {
    super(Direction.SERVERBOUND, "INCIDENT_ID_REQUEST", "1");
  }

  public ServerboundIncidentIdRequest(long playerId, UUID requestUuid) {
    this();
    this.playerId = playerId;
    this.requestUuid = requestUuid;
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("requestUuid").value(requestUuid.toString());
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize incident ID request packet", exception);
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
      throw new IllegalStateException("Unable to deserialize incident ID request packet", exception);
    }
  }

  public long playerId() {
    return playerId;
  }

  public UUID requestUuid() {
    return requestUuid;
  }
}
