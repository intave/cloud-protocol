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

package ac.intave.cloud.protocol.packets.player.violation;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

public final class ViolationAggregation {
  private String checkName;
  private String checkMessage;
  private int cumulativeCount;

  public ViolationAggregation() {
  }

  public ViolationAggregation(String checkName, String checkMessage, int cumulativeCount) {
    this.checkName = checkName;
    this.checkMessage = checkMessage;
    this.cumulativeCount = cumulativeCount;
  }

  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("checkName").value(checkName);
      writer.name("checkMessage").value(checkMessage);
      writer.name("cumulativeCount").value(cumulativeCount);
      writer.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to serialize violation aggregate", exception);
    }
  }

  public static ViolationAggregation deserialize(JsonReader reader) {
    try {
      ViolationAggregation aggregate = new ViolationAggregation();
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "checkName":
            aggregate.checkName = reader.nextString();
            break;
          case "checkMessage":
            aggregate.checkMessage = reader.nextString();
            break;
          case "cumulativeCount":
            aggregate.cumulativeCount = reader.nextInt();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
      return aggregate;
    } catch (IOException exception) {
      throw new IllegalStateException("Unable to deserialize violation aggregate", exception);
    }
  }

  public String checkName() {
    return checkName;
  }

  public String checkMessage() {
    return checkMessage;
  }

  public int cumulativeCount() {
    return cumulativeCount;
  }
}
