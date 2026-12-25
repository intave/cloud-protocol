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
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.io.StringWriter;

import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class ClientboundKickPlayerTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      CLIENTBOUND,
      "KICK_PLAYER",
      "1",
      JSON,
      jsonPayload(
        "{\"playerId\":42,\"reason\":\"Cloud moderation\","
          + "\"reasonComponent\":" + jsonString(ComponentSerializer.toString(new TextComponent("Cloud moderation")))
          + ",\"requestUuid\":\"" + REQUEST_UUID + "\"}"
      ),
      packet -> {
        ClientboundKickPlayer kick = (ClientboundKickPlayer) packet;
        assertEquals(42L, kick.playerId());
        assertEquals("Cloud moderation", ((TextComponent) kick.reason()).getText());
        assertEquals(REQUEST_UUID, kick.requestUuid());
      }
    );
  }

  @Test
  void preservesTranslatableReasonsAndSendsTextToLegacyPlugins() {
    StringWriter json = new StringWriter();
    new ClientboundKickPlayer(42L, KickReasons.ban(1893456000000L), REQUEST_UUID).serialize(new JsonWriter(json));
    assertTrue(json.toString().contains("\"reason\":\"You are banned"));
    assertTrue(json.toString().contains("Your ban will be removed on 2030-01-01 00:00:00 UTC"));
    ClientboundKickPlayer kick = new ClientboundKickPlayer();
    kick.deserialize(new JsonReader(new StringReader(json.toString())));
    TranslatableComponent reason = (TranslatableComponent) kick.reason();
    assertEquals("multiplayer.disconnect.banned", reason.getTranslate());
    TranslatableComponent expiration = (TranslatableComponent) reason.getExtra().get(0);
    assertEquals("multiplayer.disconnect.banned.expiration", expiration.getTranslate());
    assertEquals("2030-01-01 00:00:00 UTC", expiration.getWith().get(0).toPlainText());
  }

  @Test
  void componentTakesPrecedenceRegardlessOfFieldOrder() {
    String component = ComponentSerializer.toString(KickReasons.intave("ban.kick", "later"));
    ClientboundKickPlayer kick = new ClientboundKickPlayer();
    kick.deserialize(new JsonReader(new StringReader("{\"reasonComponent\":" + jsonString(component) + ",\"reason\":\"old\"}")));
    TranslatableComponent reason = (TranslatableComponent) kick.reason();
    assertEquals("intave.ban.kick", reason.getTranslate());
    assertEquals("later", reason.getWith().get(0).toPlainText());
  }

  @Test
  void readsOldOperatorReasonsAsLiteralText() {
    ClientboundKickPlayer kick = new ClientboundKickPlayer();
    kick.deserialize(new JsonReader(new StringReader("{\"reason\":\"{hello}\"}")));
    assertEquals("{hello}", ((TextComponent) kick.reason()).getText());
  }

  @Test
  void dispatchesToKickPlayerListener() {
    ClientboundKickPlayer kick =
      new ClientboundKickPlayer(42L, new TextComponent("Cloud moderation"), REQUEST_UUID);
    AtomicReference<ClientboundKickPlayer> dispatched = new AtomicReference<>();

    kick.accept(new Clientbound() {
      @Override
      public void onKickPlayer(ClientboundKickPlayer packet) {
        dispatched.set(packet);
      }
    });

    assertSame(kick, dispatched.get());
  }
}
