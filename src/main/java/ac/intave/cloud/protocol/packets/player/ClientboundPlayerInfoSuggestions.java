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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class ClientboundPlayerInfoSuggestions extends JsonPacket<Clientbound> {
  private long playerId;
  private UUID requestUuid;
  private List<String> names = new ArrayList<>();

  @Override
  public boolean flushImmediately() {
    return true;
  }

  public ClientboundPlayerInfoSuggestions() {
    super(Direction.CLIENTBOUND, "PLAYER_INFO_SUGGESTIONS", "1");
  }

  public ClientboundPlayerInfoSuggestions(long playerId, UUID requestUuid, List<String> names) {
    this();
    this.playerId = playerId;
    this.requestUuid = requestUuid;
    this.names = new ArrayList<>(names);
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("requestUuid").value(requestUuid.toString());
      writer.name("names").beginArray();
      for (String name : names) writer.value(name);
      writer.endArray();
      writer.endObject();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "playerId": playerId = reader.nextLong(); break;
          case "requestUuid": requestUuid = UUID.fromString(reader.nextString()); break;
          case "names":
            reader.beginArray();
            names = new ArrayList<>();
            while (reader.hasNext()) {
              if (names.size() >= ServerboundPlayerInfoRequest.MAX_RESULTS) {
                throw new IllegalArgumentException("Too many player suggestions");
              }
              names.add(reader.nextString());
            }
            reader.endArray();
            break;
          default: reader.skipValue();
        }
      }
      reader.endObject();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  public long playerId() {
    return playerId;
  }

  public UUID requestUuid() {
    return requestUuid;
  }

  public List<String> names() {
    return names;
  }
}
