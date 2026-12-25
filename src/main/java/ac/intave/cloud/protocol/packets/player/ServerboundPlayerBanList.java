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

public final class ServerboundPlayerBanList extends AttestedJsonPacket<Serverbound> {
  @Override
  public boolean flushImmediately() {
    return true;
  }

  public ServerboundPlayerBanList() {
    super(Direction.SERVERBOUND, "PLAYER_BAN_LIST", "1");
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.endObject();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public void deserializeAttested(JsonReader reader) {
    try {
      reader.beginObject();
      reader.endObject();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}
