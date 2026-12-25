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

import ac.intave.cloud.protocol.AttestedPacket;
import ac.intave.cloud.protocol.Identity;
import ac.intave.cloud.protocol.Packet;
import ac.intave.cloud.protocol.ProtocolSpecification;
import ac.intave.cloud.protocol.compression.CompressionAlgorithm;
import ac.intave.cloud.protocol.compression.ZlibCompressionAlgorithm;
import ac.intave.cloud.protocol.packets.base.ClientboundKeepAlive;
import ac.intave.cloud.protocol.packets.base.ServerboundKeepAlive;
import ac.intave.cloud.protocol.packets.player.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.zip.Deflater;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static org.junit.jupiter.api.Assertions.*;

final class BatchingTest {
	private static final CompressionAlgorithm ZLIB = new ZlibCompressionAlgorithm(Deflater.DEFAULT_COMPRESSION);

	@Test
	void loginsAndKicksFlushEarlierWritesInOrderWithoutWaitingForTheTimer() {
		Identity player = new Identity(UUID.randomUUID(), "Alice");
		urgent(new ServerboundPlayerLogin(player, 771, "1.21"));
		urgent(new ClientboundSetPlayerId(player, 123));
		urgent(new ClientboundKickPlayer(123, KickReasons.ban(1893456000000L), UUID.randomUUID()));
		urgent(new ServerboundPlayerKicked(123, "test", UUID.randomUUID()));
	}

	@Test
	void syncPacketsRoundTripAndOnlySendAddressesToTheService() {
		Identity player = new Identity(UUID.randomUUID(), "Alice");
		Identity attempt = new Identity(player.id(), player.name(), InetAddress.getLoopbackAddress());
		Ban ban = new Ban(UUID.randomUUID(), 1893456000000L, Collections.singletonList(player));
		Ban privateBan = new Ban(ban.id(), ban.expiresAtMillis(), Collections.singletonList(attempt));
		assertThrows(IllegalArgumentException.class, () -> new ClientboundBanUpdate(1, privateBan));
		assertThrows(IllegalArgumentException.class, () -> new ClientboundBanSnapshot(1, 0, true, Collections.singletonList(privateBan)));
		assertThrows(IllegalArgumentException.class, () -> new ClientboundBanSnapshot(1, 0, true, Collections.nCopies(129, ban)));
		urgent(new ServerboundBanSnapshotRequest());
		assertEquals(attempt.address(), urgent(new ServerboundBanMatch(attempt)).identity().address());
		assertEquals(ban.id(), urgent(new ClientboundBanSnapshot(1, 0, true, Collections.singletonList(ban))).bans().get(0).id());
		assertEquals(player.id(), urgent(new ClientboundBanUpdate(2, ban)).ban().original().id());
		assertEquals(ban.id(), urgent(new ClientboundBanRemoval(3, ban.id())).id());
	}

	@SuppressWarnings("unchecked")
	private <P extends Packet<?>> P urgent(P packet) {
		if (packet instanceof AttestedPacket) {
			AttestedPacket<?> request = (AttestedPacket<?>) packet;
			request.setRequestId(UUID.randomUUID());
			request.setIdempotencyToken(UUID.randomUUID());
		}
		ProtocolSpecification protocol = new ProtocolSpecification();
		EmbeddedChannel encoder = new EmbeddedChannel(
			new Batching(64 * 1024, 1, TimeUnit.DAYS), new PacketCodec(protocol, packet.direction().opposite())
		);
		EmbeddedChannel decoder = new EmbeddedChannel(new PacketCodec(protocol, packet.direction()));
		try {
			Packet<?> ordinary = packet.direction() == SERVERBOUND ? new ServerboundKeepAlive() : new ClientboundKeepAlive(123);
			assertFalse(encoder.writeOutbound(ordinary));
			assertTrue(encoder.writeOutbound(packet));
			ByteBuf frame = encoder.readOutbound();
			assertTrue(decoder.writeInbound(frame));
			assertInstanceOf(ordinary.getClass(), decoder.readInbound());
			P decoded = (P) assertInstanceOf(packet.getClass(), decoder.readInbound());
			assertNull(decoder.readInbound());
			assertNull(encoder.readOutbound());
			return decoded;
		} finally {
			encoder.finishAndReleaseAll();
			decoder.finishAndReleaseAll();
		}
	}

	@Test
	void combinesPacketsBeforeCompressionAfterMaximumDelay() {
		EmbeddedChannel channel = new EmbeddedChannel(
			new Compression(1, ZLIB),
			new Batching(64 * 1024, 50, TimeUnit.MILLISECONDS)
		);
		ByteBuf first = repeatedBytes(512, 'a');
		ByteBuf second = repeatedBytes(512, 'a');
		int separatelyCompressedSize = compressedSize(repeatedBytes(512, 'a'))
			+ compressedSize(repeatedBytes(512, 'a'));

		try {
			ChannelFuture firstWrite = channel.writeOneOutbound(first);
			ChannelFuture secondWrite = channel.writeOneOutbound(second);
			channel.flushOutbound();
			assertFalse(firstWrite.isDone());
			assertFalse(secondWrite.isDone());
			assertNull(channel.readOutbound());

			channel.advanceTimeBy(49, TimeUnit.MILLISECONDS);
			channel.runScheduledPendingTasks();
			assertNull(channel.readOutbound());

			channel.advanceTimeBy(1, TimeUnit.MILLISECONDS);
			channel.runScheduledPendingTasks();
			ByteBuf compressedBatch = channel.readOutbound();
			assertNotNull(compressedBatch);
			assertTrue(compressedBatch.readableBytes() < separatelyCompressedSize);
			assertTrue(firstWrite.isSuccess());
			assertTrue(secondWrite.isSuccess());
			assertNull(channel.readOutbound());

			EmbeddedChannel decompressor = new EmbeddedChannel(new Decompression(1, ZLIB));
			try {
				assertTrue(decompressor.writeInbound(compressedBatch));
				ByteBuf decompressed = decompressor.readInbound();
				assertEquals(1024, decompressed.readableBytes());
				while (decompressed.isReadable()) {
					assertEquals('a', decompressed.readUnsignedByte());
				}
				decompressed.release();
			} finally {
				decompressor.finishAndReleaseAll();
			}
		} finally {
			channel.finishAndReleaseAll();
		}
	}

	@Test
	void combinedFrameDecodesIntoIndividualPackets() {
		ProtocolSpecification protocol = new ProtocolSpecification();
		EmbeddedChannel encoder = new EmbeddedChannel(
			new Prepender(),
			new Compression(1, ZLIB),
			new Batching(64 * 1024, 50, TimeUnit.MILLISECONDS),
			new PacketCodec(protocol, CLIENTBOUND)
		);
		EmbeddedChannel decoder = new EmbeddedChannel(
			new Accumulator(),
			new Decompression(1, ZLIB),
			new PacketCodec(protocol, SERVERBOUND)
		);

		try {
			assertFalse(encoder.writeOutbound(
				new ServerboundKeepAlive(), new ServerboundKeepAlive()
			));
			encoder.advanceTimeBy(50, TimeUnit.MILLISECONDS);
			encoder.runScheduledPendingTasks();

			ByteBuf frame = encoder.readOutbound();
			assertNotNull(frame);
			assertTrue(decoder.writeInbound(frame));
			assertInstanceOf(ServerboundKeepAlive.class, decoder.readInbound());
			assertInstanceOf(ServerboundKeepAlive.class, decoder.readInbound());
			assertNull(decoder.readInbound());
		} finally {
			encoder.finishAndReleaseAll();
			decoder.finishAndReleaseAll();
		}
	}

	@Test
	void flushesImmediatelyWhenBatchWouldExceedMaximumSize() {
		EmbeddedChannel channel = new EmbeddedChannel(
			new Batching(8, 1, TimeUnit.DAYS)
		);
		ByteBuf first = repeatedBytes(5, 1);
		ByteBuf second = repeatedBytes(5, 2);

		try {
			channel.writeOutbound(first);
			assertNull(channel.readOutbound());

			channel.writeOneOutbound(second);
			ByteBuf flushed = channel.readOutbound();
			assertEquals(5, flushed.readableBytes());
			while (flushed.isReadable()) {
				assertEquals(1, flushed.readUnsignedByte());
			}
			flushed.release();
			assertNull(channel.readOutbound());
		} finally {
			channel.finishAndReleaseAll();
		}
	}

	private static ByteBuf repeatedBytes(int length, int value) {
		ByteBuf buffer = Unpooled.buffer(length);
		for (int index = 0; index < length; index++) {
			buffer.writeByte(value);
		}
		return buffer;
	}

	private static int compressedSize(ByteBuf input) {
		EmbeddedChannel compressor = new EmbeddedChannel(new Compression(1, ZLIB));
		try {
			assertTrue(compressor.writeOutbound(input));
			ByteBuf compressed = compressor.readOutbound();
			int size = compressed.readableBytes();
			compressed.release();
			return size;
		} finally {
			compressor.finishAndReleaseAll();
		}
	}
}

