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

import java.io.IOException;
import java.util.UUID;

public final class ClientboundRequestPermissions extends JsonPacket<Clientbound> {
  private long playerId;
  private UUID requestUuid;

  public ClientboundRequestPermissions() {
    super(Direction.CLIENTBOUND, "REQUEST_PERMISSIONS", "1");
  }

  public ClientboundRequestPermissions(long playerId, UUID requestUuid) {
    this();
    this.playerId = playerId;
    this.requestUuid = requestUuid;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("requestUuid").value(requestUuid.toString());
      writer.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException(
        "Unable to serialize permissions request packet",
        exception
      );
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
          case "requestUuid":
            requestUuid = UUID.fromString(reader.nextString());
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException(
        "Unable to deserialize permissions request packet",
        exception
      );
    }
  }

  public long playerId() {
    return playerId;
  }

  public UUID requestUuid() {
    return requestUuid;
  }
}
