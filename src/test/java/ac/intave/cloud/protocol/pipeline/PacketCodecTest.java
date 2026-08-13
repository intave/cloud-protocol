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

package ac.intave.cloud.protocol.pipeline;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.ProtocolSpecification;
import ac.intave.cloud.protocol.listener.Clientbound;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static org.junit.jupiter.api.Assertions.*;

final class PacketCodecTest {
  @Test
  void encodingFailureIsReportedAndDoesNotEmitPartialPacket() {
    EmbeddedChannel channel = new EmbeddedChannel(
      new PacketCodec(new ProtocolSpecification(), SERVERBOUND)
    );
    try {
      EncoderException exception = assertThrows(
        EncoderException.class,
        () -> channel.writeOutbound(new BrokenClientboundPacket())
      );

      String failure = describeFailure(exception);
      assertTrue(failure.contains("BROKEN_PACKET"), failure);
      assertTrue(failure.contains("clientbound"), failure);
      assertTrue(failure.contains("version 7"), failure);
      assertTrue(failure.contains("broken payload"), failure);
      assertNull(channel.readOutbound());
    } finally {
      channel.finishAndReleaseAll();
    }
  }

  @Test
  void unknownNegotiatedPacketIdIncludesProtocolContext() {
    ProtocolSpecification protocol = new ProtocolSpecification();
    protocol.overridePacketIds(
      CLIENTBOUND,
      Arrays.asList("PLAYER_CHAT")
    );
    EmbeddedChannel channel =
      new EmbeddedChannel(new PacketCodec(protocol, CLIENTBOUND));
    ByteBuf invalidPacket = Unpooled.buffer().writeByte(99);
    try {
      DecoderException exception = assertThrows(
        DecoderException.class,
        () -> channel.writeInbound(invalidPacket)
      );

      String failure = describeFailure(exception);
      assertTrue(failure.contains("clientbound"), failure);
      assertTrue(failure.contains("packet id 99"), failure);
      assertTrue(failure.contains("negotiated ids"), failure);
      assertNull(channel.readInbound());
    } finally {
      if (invalidPacket.refCnt() > 0) {
        invalidPacket.release();
      }
      channel.finishAndReleaseAll();
    }
  }

  private static final class BrokenClientboundPacket
    extends JsonPacket<Clientbound> {
    private BrokenClientboundPacket() {
      super(CLIENTBOUND, "BROKEN_PACKET", "7");
    }

    @Override
    public void serialize(JsonWriter writer) {
      throw new IllegalStateException("broken payload");
    }

    @Override
    public void deserialize(JsonReader reader) {
    }
  }

  private static String describeFailure(Throwable failure) {
    StringBuilder description = new StringBuilder();
    for (Throwable current = failure; current != null; current = current.getCause()) {
      if (description.length() > 0) {
        description.append(" caused by ");
      }
      description.append(current.getClass().getSimpleName());
      if (current.getMessage() != null) {
        description.append(": ").append(current.getMessage());
      }
    }
    return description.toString();
  }
}

