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
import ac.intave.cloud.protocol.listener.Serverbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;

public final class ServerboundViolation extends AttestedJsonPacket<Serverbound> {
  private long playerId;
  private String check;
  private String threshold;
  private String message;
  private String details;
  private double addedViolationPoints;
  private double currentVL;

  public ServerboundViolation() {
    super(SERVERBOUND, "VIOLATION", "1");
  }

  public ServerboundViolation(
    long playerId,
    String check,
    String threshold,
    String message,
    String details,
    double addedViolationPoints,
    double currentVL
  ) {
    this();
    this.playerId = playerId;
    this.check = check;
    this.threshold = threshold;
    this.message = message;
    this.details = details;
    this.addedViolationPoints = addedViolationPoints;
    this.currentVL = currentVL;
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("playerId").value(playerId);
      writer.name("check").value(check);
      writer.name("threshold").value(threshold);
      writer.name("message").value(message);
      writer.name("details").value(details);
      writer.name("addedViolationPoints").value(addedViolationPoints);
      writer.name("currentVL").value(currentVL);
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException(
        "Unable to serialize serverbound violation packet",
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
          case "check":
            check = reader.nextString();
            break;
          case "threshold":
            threshold = reader.nextString();
            break;
          case "message":
            message = reader.nextString();
            break;
          case "details":
            details = reader.nextString();
            break;
          case "addedViolationPoints":
            addedViolationPoints = reader.nextDouble();
            break;
          case "currentVL":
            currentVL = reader.nextDouble();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException(
        "Unable to deserialize serverbound violation packet",
        exception
      );
    }
  }

  public long playerId() {
    return playerId;
  }

  public String check() {
    return check;
  }

  public String threshold() {
    return threshold;
  }

  public String message() {
    return message;
  }

  public String details() {
    return details;
  }

  public double addedViolationPoints() {
    return addedViolationPoints;
  }

  public double currentVL() {
    return currentVL;
  }
}
