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

package ac.intave.cloud.protocol.packets;

import ac.intave.cloud.protocol.AttestedJsonPacket;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.listener.Serverbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

public final class ServerboundRequestTrustfactor extends AttestedJsonPacket<Serverbound> {
  private long playerId;

  public ServerboundRequestTrustfactor() {
    super(Direction.SERVERBOUND, "REQUEST_TRUSTFACTOR", "1");
  }

  public ServerboundRequestTrustfactor(long playerId) {
    this();
    this.playerId = playerId;
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException(
        "Unable to serialize trust-factor request packet",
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
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException(
        "Unable to deserialize trust-factor request packet",
        exception
      );
    }
  }

  public long playerId() {
    return playerId;
  }
}
