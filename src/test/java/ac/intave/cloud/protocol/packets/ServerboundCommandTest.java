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
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.BINARY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundCommandTest extends PacketSerializationTest {
  private static final String COMMAND = "intave notify verbose";

  @Override
  protected PacketFixture fixture() {
    return fixture(
      SERVERBOUND,
      "COMMAND",
      "2",
      BINARY,
      binaryPayload(output -> {
        output.writeLong(42L);
        output.writeUTF(COMMAND);
      }),
      packet -> {
        ServerboundCommand command = (ServerboundCommand) packet;
        assertEquals(42L, command.playerId());
        assertEquals(COMMAND, command.command());
      }
    );
  }

  @Test
  void dispatchesToCommandListener() {
    ServerboundCommand packet = new ServerboundCommand(42L, COMMAND);
    AtomicReference<ServerboundCommand> received = new AtomicReference<>();

    packet.accept(new Serverbound() {
      @Override
      public void onCommand(ServerboundCommand command) {
        received.set(command);
      }
    });

    assertSame(packet, received.get());
  }
}
