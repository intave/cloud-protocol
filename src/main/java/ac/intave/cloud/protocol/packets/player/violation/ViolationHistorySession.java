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
  private Long startedAtMillis;
  private Long stoppedAtMillis;
  private long activeTicks;
  private long passiveTicks;
  private int joins;
  private final List<ViolationAggregation> violationAggregations = new ArrayList<>();

  public ViolationHistorySession() {
  }

  public ViolationHistorySession(List<ViolationAggregation> violationAggregations) {
    this.violationAggregations.addAll(violationAggregations);
  }

  public ViolationHistorySession(
    long startedAtMillis, Long stoppedAtMillis, long activeTicks, long passiveTicks, int joins,
    List<ViolationAggregation> violationAggregations
  ) {
    this(violationAggregations);
    this.startedAtMillis = startedAtMillis;
    this.stoppedAtMillis = stoppedAtMillis;
    this.activeTicks = activeTicks;
    this.passiveTicks = passiveTicks;
    this.joins = joins;
  }

  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      if (startedAtMillis != null) {
        writer.name("startedAtMillis").value(startedAtMillis);
        if (stoppedAtMillis != null) {
          writer.name("stoppedAtMillis").value(stoppedAtMillis);
        }
        writer.name("activeTicks").value(activeTicks);
        writer.name("passiveTicks").value(passiveTicks);
        writer.name("joins").value(joins);
      }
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
          case "startedAtMillis":
            session.startedAtMillis = reader.nextLong();
            break;
          case "stoppedAtMillis":
            session.stoppedAtMillis = reader.nextLong();
            break;
          case "activeTicks":
            session.activeTicks = reader.nextLong();
            break;
          case "passiveTicks":
            session.passiveTicks = reader.nextLong();
            break;
          case "joins":
            session.joins = reader.nextInt();
            break;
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

  /** @return start time in epoch milliseconds, or null for legacy sessions without timing data */
  public Long startedAtMillis() {
    return startedAtMillis;
  }

  /** @return last seen time in epoch milliseconds, or null for ongoing or legacy sessions */
  public Long stoppedAtMillis() {
    return stoppedAtMillis;
  }

  public long activeTicks() {
    return activeTicks;
  }

  public long passiveTicks() {
    return passiveTicks;
  }

  /** @return recorded playtime at 20 ticks per second, excluding time between connections */
  public long playtimeTicks() {
    return activeTicks + passiveTicks;
  }

  public int joins() {
    return joins;
  }

  public List<ViolationAggregation> violationAggregates() {
    return violationAggregations;
  }
}
