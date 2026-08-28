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

import java.io.IOException;
import java.util.UUID;

public final class ClientboundRespondPlaytime extends JsonPacket<Clientbound> {
  private long playerId;
  private long activeTicks;
  private long passiveTicks;
  private UUID requestUuid;

  public ClientboundRespondPlaytime() {
    super(Direction.CLIENTBOUND, "RESPOND_PLAYTIME", "1");
  }

  public ClientboundRespondPlaytime(
    long playerId,
    long activeTicks,
    long passiveTicks,
    UUID requestUuid
  ) {
    this();
    this.playerId = playerId;
    this.activeTicks = activeTicks;
    this.passiveTicks = passiveTicks;
    this.requestUuid = requestUuid;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("activeTicks").value(activeTicks);
      writer.name("passiveTicks").value(passiveTicks);
      writer.name("requestUuid").value(requestUuid.toString());
      writer.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to serialize playtime response packet", exception);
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
          case "activeTicks":
            activeTicks = reader.nextLong();
            break;
          case "passiveTicks":
            passiveTicks = reader.nextLong();
            break;
          case "requestUuid":
            requestUuid = UUID.fromString(reader.nextString());
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to deserialize playtime response packet", exception);
    }
  }

  public long playerId() {
    return playerId;
  }

  public long activeTicks() {
    return activeTicks;
  }

  public long passiveTicks() {
    return passiveTicks;
  }

  public UUID requestUuid() {
    return requestUuid;
  }
}
