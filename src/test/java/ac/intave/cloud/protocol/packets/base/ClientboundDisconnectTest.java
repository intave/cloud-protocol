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

import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.io.StringWriter;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ClientboundDisconnectTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = jsonPayload(
      "{\"reason\":\"scheduled maintenance\",\"reconnectDelayMillis\":30000}"
    );
    return fixture(
      CLIENTBOUND, "DISCONNECT", "1", JSON, payload,
      packet -> {
        ClientboundDisconnect disconnect = (ClientboundDisconnect) packet;
        assertEquals("scheduled maintenance", disconnect.reason());
        assertEquals(30_000L, disconnect.reconnectDelayMillis());
      }
    );
  }

  @Test
  void reasonOnlyConstructorRequestsNoAdditionalDelay() {
    ClientboundDisconnect packet = new ClientboundDisconnect("scheduled maintenance");

    assertEquals("scheduled maintenance", packet.reason());
    assertEquals(0L, packet.reconnectDelayMillis());
  }

  @Test
  void acceptsLegacyPayloadWithoutReconnectDelay() {
    ClientboundDisconnect packet = new ClientboundDisconnect();
    packet.deserialize(new JsonReader(new StringReader(
      "{\"reason\":\"scheduled maintenance\"}"
    )));

    assertEquals("scheduled maintenance", packet.reason());
    assertEquals(0L, packet.reconnectDelayMillis());
  }

  @Test
  void preservesReconnectDelaysLargerThanAnInteger() {
    long delay = (long) Integer.MAX_VALUE + 1;
    ClientboundDisconnect packet = new ClientboundDisconnect("scheduled maintenance", delay);
    StringWriter payload = new StringWriter();
    packet.serialize(new JsonWriter(payload));
    ClientboundDisconnect decoded = new ClientboundDisconnect();
    decoded.deserialize(new JsonReader(new StringReader(payload.toString())));

    assertEquals("scheduled maintenance", decoded.reason());
    assertEquals(delay, decoded.reconnectDelayMillis());
  }

  @Test
  void rejectsNegativeReconnectDelayInConstructor() {
    assertThrows(
      IllegalArgumentException.class,
      () -> new ClientboundDisconnect("scheduled maintenance", -1)
    );
  }

  @Test
  void rejectsNegativeReconnectDelayInPayload() {
    ClientboundDisconnect packet = new ClientboundDisconnect();
    IllegalStateException exception = assertThrows(
      IllegalStateException.class,
      () -> packet.deserialize(new JsonReader(new StringReader(
        "{\"reason\":\"scheduled maintenance\",\"reconnectDelayMillis\":-1}"
      )))
    );

    assertTrue(exception.getCause() instanceof IllegalArgumentException);
  }
}
