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

import ac.intave.cloud.protocol.listener.Clientbound;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ClientboundMitigationTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = jsonPayload(
      "{\"playerId\":42,\"name\":\"reduce_reach\",\"durationMillis\":30000,"
        + "\"properties\":{\"multiplier\":0.75,\"notify\":true,"
        + "\"metadata\":{\"source\":\"cloud\"}}}"
    );
    return fixture(
      CLIENTBOUND,
      "MITIGATION",
      "1",
      JSON,
      payload,
      packet -> {
        ClientboundMitigation mitigation =
          (ClientboundMitigation) packet;
        assertEquals(42L, mitigation.playerId());
        assertEquals("reduce_reach", mitigation.mitigationName());
        assertEquals(30_000L, mitigation.durationMillis());
        assertEquals(0.75, mitigation.properties().get("multiplier").getAsDouble());
        assertTrue(mitigation.properties().get("notify").getAsBoolean());
        assertEquals(
          "cloud",
          mitigation.properties()
            .getAsJsonObject("metadata")
            .get("source")
            .getAsString()
        );
      }
    );
  }

  @Test
  void dispatchesToMitigationListener() {
    JsonObject properties = new JsonObject();
    properties.addProperty("multiplier", 0.75);
    ClientboundMitigation mitigation = new ClientboundMitigation(
      42L,
      "reduce_reach",
      30_000L,
      properties
    );
    AtomicReference<ClientboundMitigation> dispatched =
      new AtomicReference<>();

    mitigation.accept(new Clientbound() {
      @Override
      public void onMitigation(ClientboundMitigation packet) {
        dispatched.set(packet);
      }
    });

    assertSame(mitigation, dispatched.get());
  }
}
