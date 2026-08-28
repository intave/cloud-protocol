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

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.listener.Clientbound;

public final class ClientboundSetTrustfactor extends JsonPacket<Clientbound> {
  private long playerId;
  private String trustFactor;

  public ClientboundSetTrustfactor() {
    super(Direction.CLIENTBOUND, "SET_TRUSTFACTOR", "1");
  }

  public ClientboundSetTrustfactor(long playerId, String trustFactor) {
    this();
    this.playerId = playerId;
    this.trustFactor = trustFactor;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("id").value(playerId);
      writer.name("factor").value(trustFactor);
      writer.endObject();
    } catch (Exception e) {
      throw new IllegalStateException("Unable to serialize trust-factor packet", e);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.peek() == JsonToken.NAME) {
        switch (reader.nextName()) {
          case "id":
            playerId = reader.nextLong();
            break;
          case "factor":
            trustFactor = reader.nextString();
            break;
        }
      }
      while (reader.hasNext()) {
        reader.skipValue();
      }
      reader.endObject();
    } catch (Exception e) {
      throw new IllegalStateException("Unable to deserialize trust-factor packet", e);
    }
  }

  public long playerId() {
    return playerId;
  }

  @Deprecated
  public long id() {
    return playerId;
  }

  public String trustFactor() {
    return trustFactor;
  }
}
