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
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ClientboundSendActionbarTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    TextComponent line = new TextComponent("Cloud action bar");
    line.setColor(ChatColor.GOLD);
    line.setBold(true);
    String json = "{\"playerId\":42,\"line\":"
      + jsonString(ComponentSerializer.toString(line))
      + "}";
    byte[] payload = jsonPayload(json);
    return fixture(
      CLIENTBOUND, "PLAYER_ACTIONBAR", "1", JSON, payload,
      packet -> {
        ClientboundSendActionbar actionbar = (ClientboundSendActionbar) packet;
        assertEquals(42L, actionbar.playerId());
        assertEquals(
          ComponentSerializer.toString(line),
          ComponentSerializer.toString(actionbar.line())
        );
      }
    );
  }

  @Test
  void dispatchesToSendActionbarListener() {
    ClientboundSendActionbar actionbar = new ClientboundSendActionbar(
      42L,
      new TextComponent("Cloud action bar")
    );
    AtomicReference<ClientboundSendActionbar> dispatched =
      new AtomicReference<>();

    actionbar.accept(new Clientbound() {
      @Override
      public void onSendActionbar(ClientboundSendActionbar packet) {
        dispatched.set(packet);
      }
    });

    assertSame(actionbar, dispatched.get());
  }
}
