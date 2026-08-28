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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class ServerboundPlayerPermissions extends AttestedJsonPacket<Serverbound> {
  private long playerId;
  private int opLevel;
  private List<String> permissions = new ArrayList<>();
  private UUID requestUuid;

  public ServerboundPlayerPermissions() {
    super(Direction.SERVERBOUND, "PLAYER_PERMISSIONS", "1");
  }

  public ServerboundPlayerPermissions(
    long playerId,
    int opLevel,
    List<String> permissions,
    UUID requestUuid
  ) {
    this();
    this.playerId = playerId;
    this.opLevel = opLevel;
    this.permissions.addAll(permissions);
    this.requestUuid = requestUuid;
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("opLevel").value(opLevel);
      writer.name("permissions");
      writer.beginArray();
      for (String permission : permissions) {
        writer.value(permission);
      }
      writer.endArray();
      writer.name("requestUuid").value(requestUuid.toString());
      writer.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException(
        "Unable to serialize player permissions packet",
        exception
      );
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
          case "opLevel":
            opLevel = reader.nextInt();
            break;
          case "permissions":
            permissions = new ArrayList<>();
            reader.beginArray();
            while (reader.hasNext()) {
              permissions.add(reader.nextString());
            }
            reader.endArray();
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
        "Unable to deserialize player permissions packet",
        exception
      );
    }
  }

  public long playerId() {
    return playerId;
  }

  public int opLevel() {
    return opLevel;
  }

  public List<String> permissions() {
    return permissions;
  }

  public UUID requestUuid() {
    return requestUuid;
  }
}
