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

import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertFalse;

final class ClientboundEnvironmentRequestTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "ENVIRONMENT_REQUEST",
      "1",
      JSON,
      jsonPayload("{\"requestUuid\":\"" + REQUEST_UUID + "\"}"),
      packet -> {
        ClientboundEnvironmentRequest request = (ClientboundEnvironmentRequest) packet;
        assertEquals(REQUEST_UUID, request.requestUuid());
        assertFalse(request.chunkedResponse());
      }
    );
  }

  @Test
  void advertisesChunkSupportAndCanStillRequestLegacyResponses() {
    for (boolean chunked : new boolean[] {true, false}) {
      ClientboundEnvironmentRequest request = new ClientboundEnvironmentRequest(REQUEST_UUID, chunked);
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      request.serialize(new DataOutputStream(bytes));
      ClientboundEnvironmentRequest decoded = new ClientboundEnvironmentRequest();
      decoded.deserialize(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));
      assertEquals(REQUEST_UUID, decoded.requestUuid());
      assertEquals(chunked, decoded.chunkedResponse());
    }
    assertFalse(new ClientboundEnvironmentRequest(REQUEST_UUID).chunkedResponse());
  }

  @Test
  void dispatchesToEnvironmentRequestListener() {
    ClientboundEnvironmentRequest request =
      new ClientboundEnvironmentRequest(REQUEST_UUID);
    AtomicReference<ClientboundEnvironmentRequest> dispatched = new AtomicReference<>();

    request.accept(new Clientbound() {
      @Override
      public void onEnvironmentRequest(ClientboundEnvironmentRequest packet) {
        dispatched.set(packet);
      }
    });

    assertSame(request, dispatched.get());
  }
}
