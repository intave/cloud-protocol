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

import ac.intave.cloud.protocol.listener.Serverbound;
import com.google.gson.stream.JsonReader;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ServerboundExceptionReportTest extends PacketSerializationTest {
  private static final long FIRST = 1_723_456_789_012L;
  private static final long LAST = 1_723_456_790_012L;
  private static final String STACK_TRACE = "java.lang.IllegalStateException: closed\n\tat Example.run(Example.java:42)";
  private static final String CONTENT = "{\"exceptionClass\":\"java.lang.IllegalStateException\","
    + "\"message\":\"closed\",\"stackTrace\":" + jsonString(STACK_TRACE) + ",\"count\":7,"
    + "\"firstOccurrence\":1723456789012,\"lastOccurrence\":1723456790012}";

  @Override
  protected PacketFixture fixture() {
    return fixture(SERVERBOUND, "EXCEPTION_REPORT", "1", JSON, attestedJsonPayload(CONTENT), packet -> {
      ServerboundExceptionReport report = (ServerboundExceptionReport) packet;
      assertAttestation(report);
      assertEquals("java.lang.IllegalStateException", report.exceptionClass());
      assertEquals("closed", report.message());
      assertEquals(STACK_TRACE, report.stackTrace());
      assertEquals(7, report.count());
      assertEquals(FIRST, report.firstOccurrence());
      assertEquals(LAST, report.lastOccurrence());
    });
  }

  @Test
  void serializesConstructedReport() {
    ServerboundExceptionReport report = new ServerboundExceptionReport(
      "java.lang.IllegalStateException", "closed", STACK_TRACE, 7, FIRST, LAST
    );
    report.setRequestId(REQUEST_ID);
    report.setIdempotencyToken(IDEMPOTENCY_TOKEN);

    assertArrayEquals(attestedJsonPayload(CONTENT), binaryPayload(report::serialize));
  }

  @Test
  void roundTripsThrowableWithCauseAndSuppressedException() {
    IllegalStateException failure = new IllegalStateException("closed", new IllegalArgumentException("bad input"));
    failure.addSuppressed(new RuntimeException("cleanup"));
    StringWriter expectedTrace = new StringWriter();
    failure.printStackTrace(new PrintWriter(expectedTrace));

    ServerboundExceptionReport outgoing = new ServerboundExceptionReport(failure, 7, FIRST, LAST);
    outgoing.setRequestId(REQUEST_ID);
    outgoing.setIdempotencyToken(IDEMPOTENCY_TOKEN);
    ServerboundExceptionReport incoming = new ServerboundExceptionReport();
    incoming.deserialize(new DataInputStream(new ByteArrayInputStream(binaryPayload(outgoing::serialize))));

    assertAttestation(incoming);
    assertEquals(IllegalStateException.class.getName(), incoming.exceptionClass());
    assertEquals("closed", incoming.message());
    assertEquals(expectedTrace.toString(), incoming.stackTrace());
    assertEquals(7, incoming.count());
    assertEquals(FIRST, incoming.firstOccurrence());
    assertEquals(LAST, incoming.lastOccurrence());
  }

  @Test
  void usesOneConstructionTimeWhenNoRangeIsProvided() {
    long before = System.currentTimeMillis();
    ServerboundExceptionReport report = new ServerboundExceptionReport(new Exception(), 2);

    assertNull(report.message());
    assertEquals(2, report.count());
    assertTrue(report.firstOccurrence() >= before);
    assertTrue(report.firstOccurrence() <= System.currentTimeMillis());
    assertEquals(report.firstOccurrence(), report.lastOccurrence());
  }

  @Test
  void acceptsLegacyReportWithoutCountOrTimestamps() {
    ServerboundExceptionReport report = new ServerboundExceptionReport();
    report.deserializeAttested(new JsonReader(new StringReader(
      "{\"exceptionClass\":\"java.lang.Exception\",\"message\":null,"
        + "\"extra\":{},\"stackTrace\":\"java.lang.Exception\"}"
    )));

    assertNull(report.message());
    assertEquals("java.lang.Exception", report.stackTrace());
    assertEquals(1, report.count());
    assertEquals(0, report.firstOccurrence());
    assertEquals(0, report.lastOccurrence());
  }

  @Test
  void rejectsNonPositiveCounts() {
    for (int count : new int[]{0, -1}) {
      assertThrows(IllegalArgumentException.class, () -> new ServerboundExceptionReport(new Exception(), count));
      assertThrows(IllegalArgumentException.class, () -> new ServerboundExceptionReport().deserializeAttested(
        new JsonReader(new StringReader(CONTENT.replace("\"count\":7", "\"count\":" + count)))
      ));
    }
  }

  @Test
  void rejectsInvalidOccurrenceRanges() {
    assertThrows(IllegalArgumentException.class, () -> new ServerboundExceptionReport(new Exception(), 2, -1, LAST));
    assertThrows(IllegalArgumentException.class, () -> new ServerboundExceptionReport(new Exception(), 2, LAST, FIRST));
    assertThrows(IllegalArgumentException.class, () -> new ServerboundExceptionReport().deserializeAttested(
      new JsonReader(new StringReader(CONTENT.replace(Long.toString(LAST), "1")))
    ));
  }

  @Test
  void dispatchesToExceptionReportListener() {
    ServerboundExceptionReport report = new ServerboundExceptionReport();
    AtomicReference<ServerboundExceptionReport> received = new AtomicReference<>();
    report.accept(new Serverbound() {
      @Override
      public void onExceptionReport(ServerboundExceptionReport packet) {
        received.set(packet);
      }
    });
    assertSame(report, received.get());
  }
}
