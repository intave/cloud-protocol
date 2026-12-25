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
import java.util.regex.Pattern;

public final class ServerboundPlayerInfoRequest extends AttestedJsonPacket<Serverbound> {
  public static final int MIN_PREFIX = 3;
  public static final int MAX_RESULTS = 10;
  private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_.-]{1,64}");

  public static boolean validName(String value) {
    return value != null && NAME.matcher(value).matches();
  }

  private long playerId;
  private String query;
  private long targetId;
  private long sessionId;

  @Override
  public boolean flushImmediately() {
    return true;
  }

  public ServerboundPlayerInfoRequest() {
    super(Direction.SERVERBOUND, "PLAYER_INFO_REQUEST", "1");
  }

  public ServerboundPlayerInfoRequest(long playerId, String query, long targetId, long sessionId) {
    this();
    this.playerId = playerId;
    this.query = query;
    this.targetId = targetId;
    this.sessionId = sessionId;
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("query").value(query);
      writer.name("targetId").value(targetId);
      writer.name("sessionId").value(sessionId);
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
          case "query": query = reader.nextString(); break;
          case "targetId": targetId = reader.nextLong(); break;
          case "sessionId": sessionId = reader.nextLong(); break;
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

  public String query() {
    return query;
  }

  public long targetId() {
    return targetId;
  }

  public long sessionId() {
    return sessionId;
  }
}
