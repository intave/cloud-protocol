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

import ac.intave.cloud.protocol.ProtocolSpecification;
import ac.intave.cloud.protocol.compression.CompressionAlgorithm;
import ac.intave.cloud.protocol.compression.ZlibCompressionAlgorithm;
import ac.intave.cloud.protocol.packets.base.ServerboundEnvironmentResponse;
import ac.intave.cloud.protocol.packets.base.ServerboundKeepAlive;
import ac.intave.cloud.protocol.packets.base.environment.EnvironmentPlayer;
import ac.intave.cloud.protocol.packets.base.environment.EnvironmentPlugin;
import ac.intave.cloud.protocol.packets.base.environment.EnvironmentWorld;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonWriter;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.zip.Deflater;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static org.junit.jupiter.api.Assertions.*;

final class LargeEnvironmentResponseTest {
  @ParameterizedTest
  @CsvSource({"false, false", "false, true", "true, false", "true, true"})
  void roundTripsAllClassHashesThroughFragmentedFrames(boolean negotiatedIds, boolean compressed)
    throws IOException {
    Map<String, String> hashes = new HashMap<>();
    String hash = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    for (int i = 0; i < 40_000; i++) {
      hashes.put("example/plugin/generated/Class" + i + ".class", hash);
    }
    ServerboundEnvironmentResponse source = new ServerboundEnvironmentResponse(
      "Paper@1.21.4",
      Collections.singletonList(new EnvironmentPlugin("Example", "1.0", hash, hashes)),
      Collections.singletonList(new EnvironmentPlayer(UUID.randomUUID(), "Player", "SURVIVAL")),
      Collections.singletonList(new EnvironmentWorld(UUID.randomUUID(), "world_\u4e16\ud83d\ude00")),
      null, UUID.randomUUID(), 0, 2
    );
    source.setIdempotencyToken(UUID.randomUUID());
    source.setRequestId(UUID.randomUUID());
    ServerboundEnvironmentResponse second = new ServerboundEnvironmentResponse(
      source.serverVersion(),
      Collections.singletonList(new EnvironmentPlugin("Second", "1.0", hash, Collections.singletonMap("Second.class", hash))),
      Collections.emptyList(), Collections.emptyList(), null, source.requestUuid(), 1, 2
    );
    second.setIdempotencyToken(UUID.randomUUID());
    second.setRequestId(UUID.randomUUID());
    String expectedJson = json(source);
    assertTrue(expectedJson.getBytes(StandardCharsets.UTF_8).length > 3_730_636);

    ProtocolSpecification protocol = new ProtocolSpecification();
    if (negotiatedIds) {
      protocol.overridePacketIds(SERVERBOUND, Arrays.asList("ENVIRONMENT_RESPONSE", "KEEP_ALIVE"));
    }
    int threshold = compressed ? 256 : Integer.MAX_VALUE;
    CompressionAlgorithm algorithm = new ZlibCompressionAlgorithm(Deflater.DEFAULT_COMPRESSION);
    EmbeddedChannel encoder = new EmbeddedChannel(
      new Prepender(), new Compression(threshold, algorithm), new PacketCodec(protocol, CLIENTBOUND)
    );
    EmbeddedChannel decoder = new EmbeddedChannel(
      new Accumulator(), new Decompression(threshold, algorithm), new PacketCodec(protocol, SERVERBOUND)
    );
    ByteBuf frames = Unpooled.buffer();
    try {
      assertTrue(encoder.writeOutbound(source, second, new ServerboundKeepAlive()));
      ByteBuf frame;
      while ((frame = encoder.readOutbound()) != null) {
        try {
          frames.writeBytes(frame);
        } finally {
          frame.release();
        }
      }
      // Split both the frame header and payload, then deliver the following packet together.
      assertFalse(decoder.writeInbound(frames.readRetainedSlice(3)));
      assertFalse(decoder.writeInbound(frames.readRetainedSlice(frames.readableBytes() / 2)));
      assertTrue(decoder.writeInbound(frames.readRetainedSlice(frames.readableBytes())));

      ServerboundEnvironmentResponse actual = assertInstanceOf(
        ServerboundEnvironmentResponse.class, decoder.readInbound()
      );
      assertEquals(source.requestUuid(), actual.requestUuid());
      assertEquals(source.idempotencyToken(), actual.idempotencyToken());
      assertEquals(source.requestId(), actual.requestId());
      assertEquals(0, actual.chunkIndex());
      assertEquals(2, actual.chunkCount());
      JsonElement actualJson = new JsonParser().parse(json(actual));
      assertEquals(40_000, actualJson.getAsJsonObject().getAsJsonObject("content")
        .getAsJsonArray("plugins").get(0).getAsJsonObject()
        .getAsJsonObject("classSha256s").entrySet().size());
      assertEquals(new JsonParser().parse(expectedJson), actualJson);
      ServerboundEnvironmentResponse actualSecond = assertInstanceOf(
        ServerboundEnvironmentResponse.class, decoder.readInbound()
      );
      assertEquals(1, actualSecond.chunkIndex());
      assertEquals(2, actualSecond.chunkCount());
      assertEquals(new JsonParser().parse(json(second)), new JsonParser().parse(json(actualSecond)));
      assertInstanceOf(ServerboundKeepAlive.class, decoder.readInbound());
      assertNull(decoder.readInbound());
    } finally {
      frames.release();
      encoder.finishAndReleaseAll();
      decoder.finishAndReleaseAll();
    }
  }

  private static String json(ServerboundEnvironmentResponse response) throws IOException {
    StringWriter string = new StringWriter();
    try (JsonWriter writer = new JsonWriter(string)) {
      response.serialize(writer);
    }
    return string.toString();
  }
}
