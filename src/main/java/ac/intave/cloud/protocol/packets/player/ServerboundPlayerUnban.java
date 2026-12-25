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

/** Unban by name or UUID, including after logout. */
public final class ServerboundPlayerUnban extends AttestedJsonPacket<Serverbound> {
  private String target;

  @Override
  public boolean flushImmediately() {
    return true;
  }

  public ServerboundPlayerUnban() {
    super(Direction.SERVERBOUND, "PLAYER_UNBAN", "1");
  }

  public ServerboundPlayerUnban(String target) {
    this();
    this.target = target;
    validate();
  }

  private void validate() {
    if (!ServerboundPlayerInfoRequest.validName(target)) {
      throw new IllegalArgumentException("Expected a player name or UUID");
    }
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    validate();
    try {
      writer.beginObject();
      writer.name("target").value(target);
      writer.endObject();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void deserializeAttested(JsonReader reader) {
    try {
      reader.beginObject();
      if (!reader.hasNext() || !"target".equals(reader.nextName())) {
        throw new IllegalArgumentException("Missing unban target");
      }
      target = reader.nextString();
      reader.endObject();
      validate();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  public String target() {
    return target;
  }
}
