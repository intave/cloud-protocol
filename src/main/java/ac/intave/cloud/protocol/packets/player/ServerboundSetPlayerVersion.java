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

public final class ServerboundSetPlayerVersion extends AttestedJsonPacket<Serverbound> {
  private long playerId;
  private int playerVersion;

  public ServerboundSetPlayerVersion() {
    super(Direction.SERVERBOUND, "SET_PLAYER_VERSION", "1");
  }

  public ServerboundSetPlayerVersion(long playerId, int playerVersion) {
    this();
    this.playerId = playerId;
    this.playerVersion = playerVersion;
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("playerVersion").value(playerVersion);
      writer.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException(
        "Unable to serialize set player version packet",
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
          case "playerVersion":
            playerVersion = reader.nextInt();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException(
        "Unable to deserialize set player version packet",
        exception
      );
    }
  }

  public long playerId() {
    return playerId;
  }

  public int playerVersion() {
    return playerVersion;
  }
}
