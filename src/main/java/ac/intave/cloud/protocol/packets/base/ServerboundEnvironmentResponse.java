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
import ac.intave.cloud.protocol.packets.base.environment.EnvironmentPlayer;
import ac.intave.cloud.protocol.packets.base.environment.EnvironmentPlugin;
import ac.intave.cloud.protocol.packets.base.environment.EnvironmentStats;
import ac.intave.cloud.protocol.packets.base.environment.EnvironmentWorld;
import ac.intave.cloud.protocol.listener.Serverbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public final class ServerboundEnvironmentResponse extends AttestedJsonPacket<Serverbound> {
  private String serverVersion;
  private List<EnvironmentPlugin> plugins = new ArrayList<>();
  private List<EnvironmentPlayer> onlinePlayers = new ArrayList<>();
  private List<EnvironmentWorld> loadedWorlds = new ArrayList<>();
  private EnvironmentStats stats;
  private UUID requestUuid;
  private int chunkIndex;
  private int chunkCount = 1;

  public ServerboundEnvironmentResponse() {
    super(Direction.SERVERBOUND, "ENVIRONMENT_RESPONSE", "1");
  }

  public ServerboundEnvironmentResponse(
    String serverVersion,
    Collection<EnvironmentPlugin> plugins,
    UUID requestUuid
  ) {
    this(serverVersion, plugins, new ArrayList<>(), new ArrayList<>(), requestUuid);
  }

  public ServerboundEnvironmentResponse(
    String serverVersion,
    Collection<EnvironmentPlugin> plugins,
    Collection<EnvironmentPlayer> onlinePlayers,
    Collection<EnvironmentWorld> loadedWorlds,
    UUID requestUuid
  ) {
    this(serverVersion, plugins, onlinePlayers, loadedWorlds, null, requestUuid);
  }

  public ServerboundEnvironmentResponse(
    String serverVersion,
    Collection<EnvironmentPlugin> plugins,
    Collection<EnvironmentPlayer> onlinePlayers,
    Collection<EnvironmentWorld> loadedWorlds,
    EnvironmentStats stats,
    UUID requestUuid
  ) {
    this(serverVersion, plugins, onlinePlayers, loadedWorlds, stats, requestUuid, 0, 1);
  }

  /**
   * One chunk of a response, correlated by requestUuid. Chunks are indexed from zero;
   * only chunk zero carries the player/world inventory and optional stats.
   * Each chunk has its own attestation and may be retried independently.
   */
  public ServerboundEnvironmentResponse(
    String serverVersion,
    Collection<EnvironmentPlugin> plugins,
    Collection<EnvironmentPlayer> onlinePlayers,
    Collection<EnvironmentWorld> loadedWorlds,
    EnvironmentStats stats,
    UUID requestUuid,
    int chunkIndex,
    int chunkCount
  ) {
    this();
    this.serverVersion = serverVersion;
    this.plugins.addAll(plugins);
    this.onlinePlayers.addAll(onlinePlayers);
    this.loadedWorlds.addAll(loadedWorlds);
    this.stats = stats;
    this.requestUuid = requestUuid;
    this.chunkIndex = chunkIndex;
    this.chunkCount = chunkCount;
    validateChunks();
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      validateChunks();
      writer.beginObject();
      writer.name("serverVersion").value(serverVersion);
      writer.name("plugins");
      writer.beginArray();
      for (EnvironmentPlugin plugin : plugins) {
        plugin.serialize(writer);
      }
      writer.endArray();
      writer.name("onlinePlayers");
      writer.beginArray();
      for (EnvironmentPlayer player : onlinePlayers) {
        player.serialize(writer);
      }
      writer.endArray();
      writer.name("loadedWorlds");
      writer.beginArray();
      for (EnvironmentWorld world : loadedWorlds) {
        world.serialize(writer);
      }
      writer.endArray();
      if (stats != null) {
        writer.name("stats");
        stats.serialize(writer);
      }
      writer.name("requestUuid").value(requestUuid.toString());
      if (chunkCount > 1) {
        writer.name("chunkIndex").value(chunkIndex);
        writer.name("chunkCount").value(chunkCount);
      }
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize environment response packet", exception);
    }
  }

  @Override
  public void deserializeAttested(JsonReader reader) {
    try {
      chunkIndex = 0;
      chunkCount = 1;
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "serverVersion":
            serverVersion = reader.nextString();
            break;
          case "plugins":
            plugins = new ArrayList<>();
            reader.beginArray();
            while (reader.hasNext()) {
              plugins.add(EnvironmentPlugin.from(reader));
            }
            reader.endArray();
            break;
          case "onlinePlayers":
            onlinePlayers = new ArrayList<>();
            reader.beginArray();
            while (reader.hasNext()) {
              onlinePlayers.add(EnvironmentPlayer.from(reader));
            }
            reader.endArray();
            break;
          case "loadedWorlds":
            loadedWorlds = new ArrayList<>();
            reader.beginArray();
            while (reader.hasNext()) {
              loadedWorlds.add(EnvironmentWorld.from(reader));
            }
            reader.endArray();
            break;
          case "stats":
            stats = EnvironmentStats.from(reader);
            break;
          case "requestUuid":
            requestUuid = UUID.fromString(reader.nextString());
            break;
          case "chunkIndex":
            chunkIndex = reader.nextInt();
            break;
          case "chunkCount":
            chunkCount = reader.nextInt();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
      validateChunks();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize environment response packet", exception);
    }
  }

  public String serverVersion() {
    return serverVersion;
  }

  public List<EnvironmentPlugin> plugins() {
    return plugins;
  }

  public List<EnvironmentPlayer> onlinePlayers() {
    return onlinePlayers;
  }

  public List<EnvironmentWorld> loadedWorlds() {
    return loadedWorlds;
  }

  public EnvironmentStats stats() {
    return stats;
  }

  public UUID requestUuid() {
    return requestUuid;
  }

  public int chunkIndex() {
    return chunkIndex;
  }

  public int chunkCount() {
    return chunkCount;
  }

  private void validateChunks() {
    if (chunkCount <= 0 || chunkIndex < 0 || chunkIndex >= chunkCount) {
      throw new IllegalArgumentException("Invalid environment chunk index " + chunkIndex + "/" + chunkCount);
    }
  }
}
