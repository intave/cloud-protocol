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
import ac.intave.cloud.protocol.packets.player.playtime.PlaytimeOfDay;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public final class ClientboundRespondPlaytime extends JsonPacket<Clientbound> {
  public static final int MAX_DAYS = 90;

  private long playerId;
  private PlaytimeOfDay[] playtimeOfDay;
  private UUID requestUuid;

  public ClientboundRespondPlaytime() {
    super(Direction.CLIENTBOUND, "RESPOND_PLAYTIME", "1");
  }

  public ClientboundRespondPlaytime(
    long playerId,
    PlaytimeOfDay[] playtimeOfDay,
    UUID requestUuid
  ) {
    this();
    this.playerId = playerId;
    this.playtimeOfDay = playtimeOfDay;
    this.requestUuid = requestUuid;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("playtimeOfDay");
      writer.beginArray();
      if (playtimeOfDay != null) {
        for (PlaytimeOfDay batch : playtimeOfDay) {
          batch.serialize(writer);
        }
      }
      writer.endArray();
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
          case "playtimeOfDay":
            List<PlaytimeOfDay> batches = new ArrayList<>(MAX_DAYS);
            reader.beginArray();
            while (reader.hasNext()) {
              batches.add(PlaytimeOfDay.deserialize(reader));
            }
            reader.endArray();
            if (batches.size() > MAX_DAYS) {
              throw new IllegalStateException(
                "playtimeOfDay must not contain more than " + MAX_DAYS + " entries"
              );
            }
            playtimeOfDay = batches.toArray(new PlaytimeOfDay[0]);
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

  public PlaytimeOfDay[] playtimeOfDay() {
    return playtimeOfDay;
  }

  public UUID requestUuid() {
    return requestUuid;
  }
}
