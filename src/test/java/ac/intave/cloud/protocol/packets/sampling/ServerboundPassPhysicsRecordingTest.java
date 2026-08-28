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

import ac.intave.cloud.protocol.packets.PacketSerializationTest;

import java.util.UUID;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.BINARY;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class ServerboundPassPhysicsRecordingTest extends PacketSerializationTest {
	@Override
	protected PacketFixture fixture() {
		UUID recordingId = UUID.fromString("bbbbbbbb-cccc-dddd-eeee-ffffffffffff");
		byte[] secondChunk = {0, 1, 2};
		byte[] payload = binaryPayload(output -> {
			output.writeLong(42L);
			writeUuid(output, recordingId);
			output.writeInt(0);
			output.writeInt(765);
			output.writeUTF("1.21.4");
			output.writeUTF("moved incorrectly");
			output.writeUTF("delta 0.5");
			output.writeDouble(2.5);
			output.writeDouble(42.5);
			output.writeInt(1);
			output.writeInt(2);
			output.writeInt(secondChunk.length);
			output.write(secondChunk);
		});
		return fixture(
			SERVERBOUND,
			"PASS_PHYSICS_RECORDING",
			"1",
			BINARY,
			payload,
			packet -> {
				ServerboundPassPhysicsRecording physics =
					(ServerboundPassPhysicsRecording) packet;
				assertEquals(42L, physics.playerId());
				assertEquals(recordingId, physics.recordingId());
				assertEquals(0, physics.frameCount());
				assertEquals(765, physics.clientProtocolVersion());
				assertEquals("1.21.4", physics.serverVersion());
				assertEquals("moved incorrectly", physics.reason());
				assertEquals("delta 0.5", physics.details());
				assertEquals(2.5, physics.addedViolationPoints());
				assertEquals(42.5, physics.violationLevelAfter());
				assertEquals(1, physics.chunkIndex());
				assertEquals(2, physics.chunkCount());
				assertArrayEquals(secondChunk, physics.data());
			}
		);
	}
}
