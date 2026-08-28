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

package ac.intave.cloud.protocol.packets.sampling;

import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static ac.intave.cloud.protocol.packets.sampling.ClientboundSampleReceipt.ReceiptStatus.MISSING_CHUNKS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class ClientboundSampleReceiptTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "SAMPLE_RECEIPT",
      "1",
      JSON,
      jsonPayload(
        "{\"playerId\":42,\"transmissionId\":\"" + TRANSMISSION_ID + "\","
          + "\"status\":\"MISSING_CHUNKS\",\"acknowledgedThrough\":3,"
          + "\"missingSubIndexes\":[4,6],\"receiveWindow\":8,"
          + "\"retryAfterMillis\":250,\"reason\":\"missing sample chunks\"}"
      ),
      packet -> {
        ClientboundSampleReceipt receipt = (ClientboundSampleReceipt) packet;
        assertEquals(42L, receipt.playerId());
        assertEquals(TRANSMISSION_ID, receipt.transmissionId());
        assertEquals(MISSING_CHUNKS, receipt.status());
        assertEquals(3L, receipt.acknowledgedThrough());
        assertEquals(Arrays.asList(4L, 6L), receipt.missingSubIndexes());
        assertEquals(8, receipt.receiveWindow());
        assertEquals(250L, receipt.retryAfterMillis());
        assertEquals("missing sample chunks", receipt.reason());
      }
    );
  }

  @Test
  void dispatchesToSampleReceiptListener() {
    ClientboundSampleReceipt receipt = new ClientboundSampleReceipt(
      42L,
      TRANSMISSION_ID,
      ClientboundSampleReceipt.ReceiptStatus.COMPLETED,
      7L,
      Collections.emptyList(),
      16,
      0,
      null
    );
    AtomicReference<ClientboundSampleReceipt> dispatched = new AtomicReference<>();

    receipt.accept(new Clientbound() {
      @Override
      public void onSampleReceipt(ClientboundSampleReceipt packet) {
        dispatched.set(packet);
      }
    });

    assertSame(receipt, dispatched.get());
  }

  @Test
  void rejectsDuplicateMissingSubIndexes() {
    assertThrows(
      IllegalArgumentException.class,
      () -> new ClientboundSampleReceipt(
        42L,
        TRANSMISSION_ID,
        MISSING_CHUNKS,
        3L,
        Arrays.asList(4L, 4L),
        8,
        0,
        null
      )
    );
  }

  @Test
  void rejectsInvalidReceiveWindow() {
    assertThrows(
      IllegalArgumentException.class,
      () -> new ClientboundSampleReceipt(
        42L,
        TRANSMISSION_ID,
        ClientboundSampleReceipt.ReceiptStatus.THROTTLED,
        -1,
        Collections.emptyList(),
        ClientboundSampleReceipt.MAX_RECEIVE_WINDOW + 1,
        1_000,
        "backpressure"
      )
    );
  }
}
