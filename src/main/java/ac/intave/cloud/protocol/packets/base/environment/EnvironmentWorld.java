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

public final class EnvironmentWorld implements JsonSerializable {
  private UUID id;
  private String name;

  private EnvironmentWorld() {
  }

  public EnvironmentWorld(UUID id, String name) {
    this.id = id;
    this.name = name;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("id").value(id.toString());
      writer.name("name").value(name);
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize environment world", exception);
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
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize environment world", exception);
    }
  }

  public UUID id() {
    return id;
  }

  public String name() {
    return name;
  }

  public static EnvironmentWorld from(JsonReader reader) {
    EnvironmentWorld world = new EnvironmentWorld();
    world.deserialize(reader);
    return world;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }
    if (!(object instanceof EnvironmentWorld)) {
      return false;
    }
    EnvironmentWorld world = (EnvironmentWorld) object;
    return Objects.equals(id, world.id) && Objects.equals(name, world.name);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, name);
  }
}
