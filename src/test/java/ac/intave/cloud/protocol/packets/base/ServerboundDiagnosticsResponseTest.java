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

import ac.intave.cloud.protocol.listener.Serverbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ServerboundDiagnosticsResponseTest extends PacketSerializationTest {
  private static final long COLLECTED_AT_MILLIS = 1_725_000_000_000L;

  @Override
  protected PacketFixture fixture() {
    return fixture(
      SERVERBOUND,
      "DIAGNOSTICS_RESPONSE",
      "1",
      JSON,
      attestedJsonPayload(
        "{\"requestUuid\":\"" + REQUEST_UUID + "\","
          + "\"collectedAtMillis\":" + COLLECTED_AT_MILLIS + ","
          + "\"diagnostics\":{\"configurationHashes\":{\"checks\":\"abc123\"},"
          + "\"timings\":[{\"name\":\"movement\",\"nanos\":42000}]},"
          + "\"errors\":{\"checkStates\":\"section unavailable\"},"
          + "\"truncated\":true}"
      ),
      packet -> {
        ServerboundDiagnosticsResponse response =
          (ServerboundDiagnosticsResponse) packet;
        assertAttestation(packet);
        assertEquals(REQUEST_UUID, response.requestUuid());
        assertEquals(COLLECTED_AT_MILLIS, response.collectedAtMillis());
        assertEquals(
          "abc123",
          response.diagnostics()
            .getAsJsonObject("configurationHashes")
            .get("checks")
            .getAsString()
        );
        assertEquals(
          42_000,
          response.diagnostics()
            .getAsJsonArray("timings")
            .get(0)
            .getAsJsonObject()
            .get("nanos")
            .getAsInt()
        );
        assertEquals("section unavailable", response.errors().get("checkStates"));
        assertTrue(response.truncated());
      }
    );
  }

  @Test
  void dispatchesToDiagnosticsResponseListener() {
    JsonObject diagnostics = new JsonObject();
    diagnostics.add("timings", new JsonArray());
    Map<String, String> errors = new LinkedHashMap<>();
    errors.put("checkStates", "section unavailable");
    ServerboundDiagnosticsResponse response = new ServerboundDiagnosticsResponse(
      REQUEST_UUID,
      COLLECTED_AT_MILLIS,
      diagnostics,
      errors,
      false
    );
    AtomicReference<ServerboundDiagnosticsResponse> dispatched = new AtomicReference<>();

    response.accept(new Serverbound() {
      @Override
      public void onDiagnosticsResponse(ServerboundDiagnosticsResponse packet) {
        dispatched.set(packet);
      }
    });

    assertSame(response, dispatched.get());
  }

  @Test
  void copiesMutableConstructorArguments() {
    JsonObject diagnostics = new JsonObject();
    diagnostics.addProperty("value", 1);
    Map<String, String> errors = new LinkedHashMap<>();
    errors.put("timings", "unavailable");

    ServerboundDiagnosticsResponse response = new ServerboundDiagnosticsResponse(
      REQUEST_UUID,
      COLLECTED_AT_MILLIS,
      diagnostics,
      errors,
      false
    );
    diagnostics.addProperty("value", 2);
    errors.clear();

    assertEquals(1, response.diagnostics().get("value").getAsInt());
    assertEquals(Collections.singletonMap("timings", "unavailable"), response.errors());
  }
}
