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

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ClientboundEnvironmentRequestTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "ENVIRONMENT_REQUEST",
      "1",
      JSON,
      jsonPayload("{\"requestUuid\":\"" + REQUEST_UUID + "\"}"),
      packet -> assertEquals(
        REQUEST_UUID,
        ((ClientboundEnvironmentRequest) packet).requestUuid()
      )
    );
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
