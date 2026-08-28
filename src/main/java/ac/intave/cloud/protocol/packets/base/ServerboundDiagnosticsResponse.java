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

package ac.intave.cloud.protocol.packets.base;

import ac.intave.cloud.protocol.AttestedJsonPacket;
import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.listener.Serverbound;
import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class ServerboundDiagnosticsResponse extends AttestedJsonPacket<Serverbound> {
  private UUID requestUuid;
  private long collectedAtMillis;
  private JsonObject diagnostics = new JsonObject();
  private Map<String, String> errors = new LinkedHashMap<>();
  private boolean truncated;

  public ServerboundDiagnosticsResponse() {
    super(Direction.SERVERBOUND, "DIAGNOSTICS_RESPONSE", "1");
  }

  public ServerboundDiagnosticsResponse(
    UUID requestUuid,
    long collectedAtMillis,
    JsonObject diagnostics,
    Map<String, String> errors,
    boolean truncated
  ) {
    this();
    this.requestUuid = requestUuid;
    this.collectedAtMillis = collectedAtMillis;
    this.diagnostics = diagnostics.deepCopy();
    this.errors.putAll(errors);
    this.truncated = truncated;
  }

  @Override
  public void serializeAttested(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("requestUuid").value(requestUuid.toString());
      writer.name("collectedAtMillis").value(collectedAtMillis);
      writer.name("diagnostics");
      Streams.write(diagnostics, writer);
      writer.name("errors");
      writer.beginObject();
      for (Map.Entry<String, String> error : errors.entrySet()) {
        writer.name(error.getKey()).value(error.getValue());
      }
      writer.endObject();
      writer.name("truncated").value(truncated);
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize diagnostics response packet", exception);
    }
  }

  @Override
  public void deserializeAttested(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "requestUuid":
            requestUuid = UUID.fromString(reader.nextString());
            break;
          case "collectedAtMillis":
            collectedAtMillis = reader.nextLong();
            break;
          case "diagnostics":
            diagnostics = Streams.parse(reader).getAsJsonObject();
            break;
          case "errors":
            errors = new LinkedHashMap<>();
            reader.beginObject();
            while (reader.hasNext()) {
              errors.put(reader.nextName(), reader.nextString());
            }
            reader.endObject();
            break;
          case "truncated":
            truncated = reader.nextBoolean();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize diagnostics response packet", exception);
    }
  }

  public UUID requestUuid() {
    return requestUuid;
  }

  public long collectedAtMillis() {
    return collectedAtMillis;
  }

  public JsonObject diagnostics() {
    return diagnostics;
  }

  public Map<String, String> errors() {
    return errors;
  }

  public boolean truncated() {
    return truncated;
  }
}
