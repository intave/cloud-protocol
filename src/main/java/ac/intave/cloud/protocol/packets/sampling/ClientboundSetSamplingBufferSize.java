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

package ac.intave.cloud.protocol.packets.sampling;

import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.listener.Clientbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

public final class ClientboundSetSamplingBufferSize extends JsonPacket<Clientbound> {
  private long playerId;
  private int bufferSize;

  public ClientboundSetSamplingBufferSize() {
    super(Direction.CLIENTBOUND, "SET_SAMPLING_BUFFER_SIZE", "1");
  }

  public ClientboundSetSamplingBufferSize(long playerId, int bufferSize) {
    this();
    this.playerId = playerId;
    this.bufferSize = bufferSize;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("bufferSize").value(bufferSize);
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException(
        "Unable to serialize sampling buffer size packet",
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
          case "bufferSize":
            bufferSize = reader.nextInt();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException(
        "Unable to deserialize sampling buffer size packet",
        exception
      );
    }
  }

  public long playerId() {
    return playerId;
  }

  public int bufferSize() {
    return bufferSize;
  }
}
