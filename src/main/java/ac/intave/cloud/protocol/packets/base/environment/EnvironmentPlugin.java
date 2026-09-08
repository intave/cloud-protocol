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

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class EnvironmentPlugin implements JsonSerializable {
  private String name;
  private String version;
  private String sha256;
  private Map<String, String> classSha256s = new HashMap<>();

  private EnvironmentPlugin() {
  }

  public EnvironmentPlugin(
    String name, String version, String sha256,
    Map<String, String> classSha256s
  ) {
    this.name = name;
    this.version = version;
    this.sha256 = sha256;
    this.classSha256s = classSha256s;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("name").value(name);
      writer.name("version").value(version);
      writer.name("sha256").value(sha256);
      writer.name("classSha256s");
      writer.beginObject();
      for (Map.Entry<String, String> entry : classSha256s.entrySet()) {
        writer.name(entry.getKey()).value(entry.getValue());
      }
      writer.endObject();
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize environment plugin", exception);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "name":
            name = reader.nextString();
            break;
          case "version":
            version = reader.nextString();
            break;
          case "sha256":
            sha256 = reader.nextString();
            break;
          case "classSha256s":
            classSha256s = new HashMap<>();
            reader.beginObject();
            while (reader.hasNext()) {
              classSha256s.put(reader.nextName(), reader.nextString());
            }
            reader.endObject();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize environment plugin", exception);
    }
  }

  public String name() {
    return name;
  }

  public String version() {
    return version;
  }

  public String sha256() {
    return sha256;
  }

  public static EnvironmentPlugin from(JsonReader reader) {
    EnvironmentPlugin plugin = new EnvironmentPlugin();
    plugin.deserialize(reader);
    return plugin;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }
    if (!(object instanceof EnvironmentPlugin)) {
      return false;
    }
    EnvironmentPlugin plugin = (EnvironmentPlugin) object;
    return Objects.equals(name, plugin.name)
      && Objects.equals(version, plugin.version)
      && Objects.equals(sha256, plugin.sha256);
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, version, sha256);
  }
}
