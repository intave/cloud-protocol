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

package ac.intave.cloud.protocol.packets.logging;

import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import ac.intave.cloud.protocol.packets.player.ClientboundSetPacketLoggingState;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static ac.intave.cloud.protocol.packets.player.ClientboundSetPacketLoggingState.PacketLoggingState.START;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ClientboundSetPacketLoggingStateTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "SET_PACKET_LOGGING_STATE",
      "1",
      JSON,
      jsonPayload("{\"playerId\":42,\"state\":\"START\"}"),
      packet -> {
        ClientboundSetPacketLoggingState state =
          (ClientboundSetPacketLoggingState) packet;
        assertEquals(42L, state.playerId());
        assertEquals(START, state.newState());
      }
    );
  }

  @Test
  void dispatchesToPacketLoggingStateListener() {
    ClientboundSetPacketLoggingState state =
      new ClientboundSetPacketLoggingState(42L, START);
    AtomicReference<ClientboundSetPacketLoggingState> dispatched =
      new AtomicReference<>();

    state.accept(new Clientbound() {
      @Override
      public void onSetPacketLoggingState(ClientboundSetPacketLoggingState packet) {
        dispatched.set(packet);
      }
    });

    assertSame(state, dispatched.get());
  }
}
