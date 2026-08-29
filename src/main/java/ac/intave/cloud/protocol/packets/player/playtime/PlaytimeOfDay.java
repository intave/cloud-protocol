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

package ac.intave.cloud.protocol.packets.player.playtime;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

public final class PlaytimeOfDay {
  private String date;
  private long activeTicks;
  private long passiveTicks;

  public PlaytimeOfDay() {
  }

  public PlaytimeOfDay(String date, long activeTicks, long passiveTicks) {
    this.date = date;
    this.activeTicks = activeTicks;
    this.passiveTicks = passiveTicks;
  }

  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("date").value(date);
      writer.name("activeTicks").value(activeTicks);
      writer.name("passiveTicks").value(passiveTicks);
      writer.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to serialize playtime of day entry", exception);
    }
  }

  public static PlaytimeOfDay deserialize(JsonReader reader) {
    try {
      PlaytimeOfDay entry = new PlaytimeOfDay();
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "date":
            entry.date = reader.nextString();
            break;
          case "activeTicks":
            entry.activeTicks = reader.nextLong();
            break;
          case "passiveTicks":
            entry.passiveTicks = reader.nextLong();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
      return entry;
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to deserialize playtime of day entry", exception);
    }
  }

  public String date() {
    return date;
  }

  public long activeTicks() {
    return activeTicks;
  }

  public long passiveTicks() {
    return passiveTicks;
  }
}
