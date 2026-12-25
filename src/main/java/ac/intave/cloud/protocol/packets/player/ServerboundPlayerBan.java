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

/** Only a live player ID assigned by this connection can start a ban. */
public final class ServerboundPlayerBan extends AttestedJsonPacket<Serverbound> {
  private long playerId;
  private int durationSeconds;

  public ServerboundPlayerBan() {
    super(Direction.SERVERBOUND, "PLAYER_BAN", "1");
  }

  public ServerboundPlayerBan(long playerId, int durationSeconds) {
    this();
    this.playerId = playerId;
    this.durationSeconds = durationSeconds;
    validate();
  }

  private void validate() {
    if (playerId <= 0 || durationSeconds <= 0) {
      throw new IllegalArgumentException("Expected a positive player ID and ban duration");
    }
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    validate();
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("durationSeconds").value(durationSeconds);
      writer.endObject();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void deserializeAttested(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "playerId": playerId = reader.nextLong(); break;
          case "durationSeconds": durationSeconds = reader.nextInt(); break;
          default: throw new IllegalArgumentException("Unexpected player ban field");
        }
      }
      reader.endObject();
      validate();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  public long playerId() {
    return playerId;
  }

  public int durationSeconds() {
    return durationSeconds;
  }
}
