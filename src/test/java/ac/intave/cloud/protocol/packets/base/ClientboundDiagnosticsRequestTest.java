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

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class ClientboundDiagnosticsRequestTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "DIAGNOSTICS_REQUEST",
      "1",
      JSON,
      jsonPayload(
        "{\"requestUuid\":\"" + REQUEST_UUID + "\",\"sections\":["
          + "\"configurationHashes\",\"checkStates\",\"timings\"],"
          + "\"maxEntriesPerSection\":100,\"maxResponseBytes\":65536}"
      ),
      packet -> {
        ClientboundDiagnosticsRequest request =
          (ClientboundDiagnosticsRequest) packet;
        assertEquals(REQUEST_UUID, request.requestUuid());
        assertEquals(
          Arrays.asList("configurationHashes", "checkStates", "timings"),
          request.sections()
        );
        assertEquals(100, request.maxEntriesPerSection());
        assertEquals(65_536, request.maxResponseBytes());
      }
    );
  }

  @Test
  void dispatchesToDiagnosticsRequestListener() {
    ClientboundDiagnosticsRequest request = new ClientboundDiagnosticsRequest(
      REQUEST_UUID,
      Collections.singletonList("recentCloudErrors"),
      25,
      16_384
    );
    AtomicReference<ClientboundDiagnosticsRequest> dispatched = new AtomicReference<>();

    request.accept(new Clientbound() {
      @Override
      public void onDiagnosticsRequest(ClientboundDiagnosticsRequest packet) {
        dispatched.set(packet);
      }
    });

    assertSame(request, dispatched.get());
  }

  @Test
  void rejectsDuplicateSections() {
    assertThrows(
      IllegalArgumentException.class,
      () -> new ClientboundDiagnosticsRequest(
        REQUEST_UUID,
        Arrays.asList("timings", "timings"),
        10,
        4_096
      )
    );
  }

  @Test
  void rejectsUnboundedResponses() {
    assertThrows(
      IllegalArgumentException.class,
      () -> new ClientboundDiagnosticsRequest(
        REQUEST_UUID,
        Collections.singletonList("timings"),
        10,
        ClientboundDiagnosticsRequest.MAX_RESPONSE_BYTES + 1
      )
    );
  }
}
