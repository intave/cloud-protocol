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

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.Identity;
import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.listener.Clientbound;

import java.io.IOException;

public final class ClientboundSetPlayerId extends JsonPacket<Clientbound> {
  private Identity identity;
  private long playerId;

  @Override
  public boolean flushImmediately() {
    return true;
  }

  public ClientboundSetPlayerId() {
    super(Direction.CLIENTBOUND, "SET_PLAYER_ID", "1");
  }

  public ClientboundSetPlayerId(Identity identity, long playerId) {
    this();
    this.identity = identity;
    this.playerId = playerId;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("identity");
      identity.serialize(writer);
      writer.name("cloudid").value(playerId);
      writer.endObject();
    } catch (IOException exception) {
      throw new RuntimeException(exception);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "identity":
            identity = Identity.from(reader);
            break;
          case "cloudid":
            playerId = reader.nextLong();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (IOException exception) {
      throw new RuntimeException(exception);
    }
  }

  public Identity identity() {
    return identity;
  }

  public long playerId() {
    return playerId;
  }

  @Deprecated
  public long id() {
    return playerId;
  }
}
