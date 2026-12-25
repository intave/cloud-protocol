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
import com.google.common.base.Throwables;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.util.Objects;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;

/**
 * Reports occurrences of the same exception. Times are epoch milliseconds.
 * Constructors without explicit times use the construction time for both endpoints.
 * Reports received without timestamps use zero for both endpoints.
 */
public final class ServerboundExceptionReport extends AttestedJsonPacket<Serverbound> {
  private String exceptionClass;
  private String message;
  private String stackTrace;
  private int count = 1;
  private long firstOccurrence;
  private long lastOccurrence;
  private boolean simulated;

  public ServerboundExceptionReport() {
    super(SERVERBOUND, "EXCEPTION_REPORT", "1");
  }

  public ServerboundExceptionReport(String exceptionClass, String message, String stackTrace, int count) {
    this();
    long now = System.currentTimeMillis();
    setReport(exceptionClass, message, stackTrace, count, now, now);
  }

  public ServerboundExceptionReport(
    String exceptionClass, String message, String stackTrace, int count, long firstOccurrence, long lastOccurrence
  ) {
    this();
    setReport(exceptionClass, message, stackTrace, count, firstOccurrence, lastOccurrence);
  }

  public ServerboundExceptionReport(Throwable throwable, int count) {
    this(throwable.getClass().getName(), throwable.getMessage(), Throwables.getStackTraceAsString(throwable), count);
  }

  public ServerboundExceptionReport(Throwable throwable, int count, long firstOccurrence, long lastOccurrence) {
    this(
      throwable.getClass().getName(), throwable.getMessage(), Throwables.getStackTraceAsString(throwable),
      count, firstOccurrence, lastOccurrence
    );
  }

  public void markSimulated() {
    simulated = true;
  }

  @Override
  public boolean flushImmediately() {
    return simulated;
  }

  private void setReport(
    String exceptionClass, String message, String stackTrace, int count, long firstOccurrence, long lastOccurrence
  ) {
    if (count < 1) {
      throw new IllegalArgumentException("count must be at least 1");
    }
    if (firstOccurrence < 0 || lastOccurrence < firstOccurrence) {
      throw new IllegalArgumentException("Expected 0 <= firstOccurrence <= lastOccurrence");
    }
    this.exceptionClass = Objects.requireNonNull(exceptionClass, "exceptionClass");
    this.message = message;
    this.stackTrace = Objects.requireNonNull(stackTrace, "stackTrace");
    this.count = count;
    this.firstOccurrence = firstOccurrence;
    this.lastOccurrence = lastOccurrence;
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("exceptionClass").value(exceptionClass);
      writer.name("message").value(message);
      writer.name("stackTrace").value(stackTrace);
      writer.name("count").value(count);
      writer.name("firstOccurrence").value(firstOccurrence);
      writer.name("lastOccurrence").value(lastOccurrence);
      if (simulated) {
        writer.name("simulated").value(true);
      }
      writer.endObject();
    } catch (IOException e) {
      throw new IllegalStateException("Unable to serialize exception report packet", e);
    }
  }

  @Override
  public void deserializeAttested(JsonReader reader) {
    try {
      String exceptionClass = null;
      String message = null;
      String stackTrace = null;
      int count = 1;
      long firstOccurrence = 0;
      long lastOccurrence = 0;
      simulated = false;
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "exceptionClass":
            exceptionClass = reader.nextString();
            break;
          case "message":
            if (reader.peek() == JsonToken.NULL) {
              reader.nextNull();
              message = null;
            } else {
              message = reader.nextString();
            }
            break;
          case "stackTrace":
            stackTrace = reader.nextString();
            break;
          case "count":
            count = reader.nextInt();
            break;
          case "firstOccurrence":
            firstOccurrence = reader.nextLong();
            break;
          case "lastOccurrence":
            lastOccurrence = reader.nextLong();
            break;
          case "simulated":
            simulated = reader.nextBoolean();
            break;
          default:
            reader.skipValue();
        }
      }
      reader.endObject();
      setReport(exceptionClass, message, stackTrace, count, firstOccurrence, lastOccurrence);
    } catch (IOException e) {
      throw new IllegalStateException("Unable to deserialize exception report packet", e);
    }
  }

  public String exceptionClass() {
    return exceptionClass;
  }

  public String message() {
    return message;
  }

  public String stackTrace() {
    return stackTrace;
  }

  public int count() {
    return count;
  }

  public long firstOccurrence() {
    return firstOccurrence;
  }

  public long lastOccurrence() {
    return lastOccurrence;
  }
}
