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

package ac.intave.cloud.protocol.packets.player;

import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import ac.intave.cloud.protocol.packets.player.violation.ViolationAggregation;
import ac.intave.cloud.protocol.packets.player.violation.ViolationHistorySession;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ClientboundViolationHistoryResponseTest extends PacketSerializationTest {
	@Override
	protected PacketFixture fixture() {
		byte[] payload = jsonPayload("{\"playerId\":42,\"sessions\":["
			+ "{\"startedAtMillis\":1723456789012,\"activeTicks\":0,\"passiveTicks\":0,\"joins\":1,\"violationAggregates\":[]},"
			+ "{\"startedAtMillis\":1723400000000,\"stoppedAtMillis\":1723403600000,"
			+ "\"activeTicks\":54000,\"passiveTicks\":6000,\"joins\":2,\"violationAggregates\":["
			+ "{\"checkName\":\"Movement.Speed\",\"checkMessage\":\"Moved too quickly\",\"cumulativeCount\":3},"
			+ "{\"checkName\":\"Combat.Reach\",\"checkMessage\":\"Attack reached too far\",\"cumulativeCount\":1}]},"
			+ "{\"violationAggregates\":[]}],\"requestUuid\":\"" + REQUEST_UUID + "\"}");
		return fixture(CLIENTBOUND, "VIOLATION_HISTORY_RESPONSE", "1", JSON, payload, packet -> {
			ClientboundViolationHistoryResponse response = (ClientboundViolationHistoryResponse) packet;
			assertEquals(42L, response.playerId());
			assertEquals(3, response.sessions().size());
			ViolationHistorySession current = response.sessions().get(0);
			assertEquals(1_723_456_789_012L, current.startedAtMillis());
			assertNull(current.stoppedAtMillis());
			assertEquals(0L, current.playtimeTicks());
			ViolationHistorySession previous = response.sessions().get(1);
			assertEquals(1_723_400_000_000L, previous.startedAtMillis());
			assertEquals(1_723_403_600_000L, previous.stoppedAtMillis());
			assertEquals(54_000L, previous.activeTicks());
			assertEquals(6_000L, previous.passiveTicks());
			assertEquals(60_000L, previous.playtimeTicks());
			assertEquals(2, previous.joins());
			assertEquals(2, previous.violationAggregates().size());
			ViolationHistorySession legacy = response.sessions().get(2);
			assertNull(legacy.startedAtMillis());
			assertNull(legacy.stoppedAtMillis());
			ViolationAggregation first = previous.violationAggregates().get(0);
			assertEquals("Movement.Speed", first.checkName());
			assertEquals("Moved too quickly", first.checkMessage());
			assertEquals(3, first.cumulativeCount());
			assertEquals(REQUEST_UUID, response.requestUuid());
		});
	}

	@Test
	void dispatchesToViolationHistoryResponseListener() {
		ClientboundViolationHistoryResponse response = new ClientboundViolationHistoryResponse(42L, Collections.singletonList(new ViolationHistorySession(Collections.singletonList(new ViolationAggregation("Movement.Speed", "Moved too quickly", 3)))), REQUEST_UUID);
		AtomicReference<ClientboundViolationHistoryResponse> dispatched = new AtomicReference<>();

		response.accept(new Clientbound() {
			@Override
			public void onViolationHistoryResponse(ClientboundViolationHistoryResponse packet) {
				dispatched.set(packet);
			}
		});

		assertSame(response, dispatched.get());
	}
}
