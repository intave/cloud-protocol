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
import java.util.ArrayList;
import java.util.List;

public final class ViolationHistorySession {
  private final List<ViolationAggregation> violationAggregations = new ArrayList<>();

  public ViolationHistorySession() {
  }

  public ViolationHistorySession(List<ViolationAggregation> violationAggregations) {
    this.violationAggregations.addAll(violationAggregations);
  }

  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("violationAggregates");
      writer.beginArray();
      for (ViolationAggregation violationAggregation : violationAggregations) {
        violationAggregation.serialize(writer);
      }
      writer.endArray();
      writer.endObject();
    } catch (IOException exception) {
      throw new IllegalStateException(
        "Unable to serialize violation history session",
        exception
      );
    }
  }

  public static ViolationHistorySession deserialize(JsonReader reader) {
    try {
      ViolationHistorySession session = new ViolationHistorySession();
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "violationAggregates":
            reader.beginArray();
            while (reader.hasNext()) {
              session.violationAggregations.add(ViolationAggregation.deserialize(reader));
            }
            reader.endArray();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
      return session;
    } catch (IOException exception) {
      throw new IllegalStateException(
        "Unable to deserialize violation history session",
        exception
      );
    }
  }

  public List<ViolationAggregation> violationAggregates() {
    return violationAggregations;
  }
}
