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

package ac.intave.cloud.protocol.packets.base.environment;

import ac.intave.cloud.protocol.JsonSerializable;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.util.Objects;
import java.util.UUID;

public final class EnvironmentPlayer implements JsonSerializable {
  private UUID id;
  private String name;
  private String gameMode;

  private EnvironmentPlayer() {
  }

  public EnvironmentPlayer(UUID id, String name) {
    this(id, name, null);
  }

  public EnvironmentPlayer(UUID id, String name, String gameMode) {
    this.id = id;
    this.name = name;
    this.gameMode = gameMode;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("id").value(id.toString());
      writer.name("name").value(name);
      if (gameMode != null) {
        writer.name("gameMode").value(gameMode);
      }
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize environment player", exception);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "id":
            id = UUID.fromString(reader.nextString());
            break;
          case "name":
            name = reader.nextString();
            break;
          case "gameMode":
            gameMode = reader.nextString();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize environment player", exception);
    }
  }

  public UUID id() {
    return id;
  }

  public String name() {
    return name;
  }

  public String gameMode() {
    return gameMode;
  }

  public static EnvironmentPlayer from(JsonReader reader) {
    EnvironmentPlayer player = new EnvironmentPlayer();
    player.deserialize(reader);
    return player;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }
    if (!(object instanceof EnvironmentPlayer)) {
      return false;
    }
    EnvironmentPlayer player = (EnvironmentPlayer) object;
    return Objects.equals(id, player.id)
      && Objects.equals(name, player.name)
      && Objects.equals(gameMode, player.gameMode);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name, gameMode);
  }
}
