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

/** Full client metadata snapshot. Unreported values are represented by "Unknown". */
public final class ServerboundMetadataUpdate extends AttestedJsonPacket<Serverbound> {
  private long playerId;
  private String clientBrand = "Unknown";
  private String language = "Unknown";

  public ServerboundMetadataUpdate() {
    super(Direction.SERVERBOUND, "METADATA_UPDATE", "1");
  }

  public ServerboundMetadataUpdate(long playerId, String clientBrand, String language) {
    this();
    this.playerId = playerId;
    if (clientBrand != null) this.clientBrand = clientBrand;
    if (language != null) this.language = language;
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("clientBrand").value(clientBrand);
      writer.name("language").value(language);
      writer.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to serialize metadata update", exception);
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
          case "clientBrand":
            clientBrand = reader.nextString();
            break;
          case "language":
            language = reader.nextString();
            break;
          default:
            reader.skipValue();
        }
      }
      reader.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to deserialize metadata update", exception);
    }
  }

  public long playerId() {
    return playerId;
  }

  public String clientBrand() {
    return clientBrand;
  }

  public String language() {
    return language;
  }
}
