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

import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.listener.Clientbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

public final class ClientboundSetPacketLoggingState extends JsonPacket<Clientbound> {
  private long playerId;
  private PacketLoggingState newState;

  public ClientboundSetPacketLoggingState() {
    super(Direction.CLIENTBOUND, "SET_PACKET_LOGGING_STATE", "1");
  }

  public ClientboundSetPacketLoggingState(long playerId, PacketLoggingState newState) {
    this();
    this.playerId = playerId;
    this.newState = newState;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      if (newState == null) {
        throw new IllegalArgumentException("newState must not be null");
      }
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("state").value(newState.name());
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException(
        "Unable to serialize packet logging state packet",
        exception
      );
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "playerId":
            playerId = reader.nextLong();
            break;
          case "state":
            newState = PacketLoggingState.valueOf(reader.nextString());
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
      if (newState == null) {
        throw new IllegalArgumentException("newState must not be null");
      }
    } catch (Exception exception) {
      throw new IllegalStateException(
        "Unable to deserialize packet logging state packet",
        exception
      );
    }
  }

  public long playerId() {
    return playerId;
  }

  public PacketLoggingState newState() {
    return newState;
  }

  public enum PacketLoggingState {
    START,
    STOP
  }
}
