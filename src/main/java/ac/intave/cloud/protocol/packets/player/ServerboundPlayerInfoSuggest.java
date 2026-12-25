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
import ac.intave.cloud.protocol.listener.Serverbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.UUID;

public final class ServerboundPlayerInfoSuggest extends JsonPacket<Serverbound> {
  private long playerId;
  private UUID requestUuid;
  private String prefix;

  @Override
  public boolean flushImmediately() {
    return true;
  }

  public ServerboundPlayerInfoSuggest() {
    super(Direction.SERVERBOUND, "PLAYER_INFO_SUGGEST", "1");
  }

  public ServerboundPlayerInfoSuggest(long playerId, UUID requestUuid, String prefix) {
    this();
    this.playerId = playerId;
    this.requestUuid = requestUuid;
    this.prefix = prefix;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("requestUuid").value(requestUuid.toString());
      writer.name("prefix").value(prefix);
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
          case "prefix": prefix = reader.nextString(); break;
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

  public String prefix() {
    return prefix;
  }
}
