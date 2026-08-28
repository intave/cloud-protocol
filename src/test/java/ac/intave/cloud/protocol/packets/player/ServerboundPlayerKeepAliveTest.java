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

import ac.intave.cloud.protocol.listener.Serverbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.BINARY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundPlayerKeepAliveTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = binaryPayload(output -> output.writeLong(42L));
    return fixture(
      SERVERBOUND, "PLAYER_KEEP_ALIVE", "1", BINARY, payload,
      packet -> assertEquals(
        42L,
        ((ServerboundPlayerKeepAlive) packet).playerId()
      )
    );
  }

  @Test
  void dispatchesToPlayerKeepAliveListener() {
    ServerboundPlayerKeepAlive keepAlive =
      new ServerboundPlayerKeepAlive(42L);
    AtomicReference<ServerboundPlayerKeepAlive> dispatched =
      new AtomicReference<>();

    keepAlive.accept(new Serverbound() {
      @Override
      public void onPlayerKeepAlive(ServerboundPlayerKeepAlive packet) {
        dispatched.set(packet);
      }
    });

    assertSame(keepAlive, dispatched.get());
  }
}
