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

import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.listener.Clientbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class ClientboundMessageChannels extends JsonPacket<Clientbound> {
  private long playerId;
  private Set<String> active = Collections.emptySet();
  private boolean immediate;

  public ClientboundMessageChannels() {
    super(Direction.CLIENTBOUND, "MESSAGE_CHANNELS", "1");
  }

  public ClientboundMessageChannels(long playerId, Set<String> active) {
    this();
    this.playerId = playerId;
    this.active = Collections.unmodifiableSet(new LinkedHashSet<>(active));
  }

  public ClientboundMessageChannels(long playerId, Set<String> active, boolean immediate) {
    this(playerId, active);
    this.immediate = immediate;
  }

  @Override
  public boolean flushImmediately() {
    return immediate;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("active").beginArray();
      for (String channel : active) writer.value(channel);
      writer.endArray();
      writer.endObject();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      Long id = null;
      Set<String> active = null;
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "playerId":
            id = reader.nextLong();
            break;
          case "active":
            active = new LinkedHashSet<>();
            reader.beginArray();
            while (reader.hasNext()) {
              String channel = reader.nextString();
              if (channel.isEmpty() || channel.length() > 64 || active.size() >= 128) {
                throw new IllegalArgumentException("Invalid message channels");
              }
              active.add(channel);
            }
            reader.endArray();
            break;
          default:
            reader.skipValue();
        }
      }
      reader.endObject();
      if (id == null || active == null) throw new IllegalArgumentException("Missing playerId or active");
      this.playerId = id;
      this.active = Collections.unmodifiableSet(active);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public long playerId() {
    return playerId;
  }

  public Set<String> active() {
    return active;
  }
}
