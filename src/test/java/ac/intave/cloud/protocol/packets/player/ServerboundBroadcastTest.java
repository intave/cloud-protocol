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
import com.google.gson.stream.JsonReader;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.StringReader;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class ServerboundBroadcastTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    TextComponent message = new TextComponent("Review \"CloudPlayer\"");
    String content = "{\"message\":" + jsonString(ComponentSerializer.toString(message)) + ","
      + "\"requiredPermissions\":[\"intave.alerts\",\"intave.staff\"]}";
    return fixture(SERVERBOUND, "BROADCAST", "1", JSON, attestedJsonPayload(content), packet -> {
      ServerboundBroadcast broadcast = (ServerboundBroadcast) packet;
      assertAttestation(broadcast);
      assertEquals("Review \"CloudPlayer\"", broadcast.message().getText());
      assertEquals(Arrays.asList("intave.alerts", "intave.staff"), broadcast.requiredPermissions());
    });
  }

  @Test
  void roundTripsFormattingAndNestedComponents() {
    TextComponent message = new TextComponent("Alert: ");
    message.setColor(ChatColor.GOLD);
    TextComponent player = new TextComponent("CloudPlayer");
    player.setBold(true);
    TextComponent detail = new TextComponent(" (online)");
    detail.setItalic(true);
    player.addExtra(detail);
    message.addExtra(player);

    ServerboundBroadcast outgoing = new ServerboundBroadcast(message, Collections.singletonList("intave.alerts"));
    outgoing.setRequestId(REQUEST_ID);
    outgoing.setIdempotencyToken(IDEMPOTENCY_TOKEN);
    byte[] payload = binaryPayload(outgoing::serialize);
    ServerboundBroadcast incoming = new ServerboundBroadcast();
    incoming.deserialize(new DataInputStream(new ByteArrayInputStream(payload)));

    assertEquals(ComponentSerializer.toString(message), ComponentSerializer.toString(incoming.message()));
    assertEquals(outgoing.requiredPermissions(), incoming.requiredPermissions());
    assertAttestation(incoming);
  }

  @Test
  void serializesBroadcastWithoutPermissionRequirements() {
    TextComponent message = new TextComponent("Hello");
    ServerboundBroadcast broadcast = new ServerboundBroadcast(message, Collections.emptyList());
    broadcast.setRequestId(REQUEST_ID);
    broadcast.setIdempotencyToken(IDEMPOTENCY_TOKEN);

    assertArrayEquals(
      attestedJsonPayload("{\"message\":" + jsonString(ComponentSerializer.toString(message)) + ",\"requiredPermissions\":[]}"),
      binaryPayload(broadcast::serialize)
    );
  }

  @Test
  void replacesPreviousPermissionsWhenDecodingAnotherBroadcast() {
    ServerboundBroadcast broadcast = new ServerboundBroadcast(new TextComponent("First"), Collections.singletonList("old"));
    broadcast.deserializeAttested(new JsonReader(new StringReader(
      "{\"requiredPermissions\":[\"new\"],\"future\":{\"labels\":[1,2]},\"message\":"
        + jsonString(ComponentSerializer.toString(new TextComponent("Second"))) + "}"
    )));

    assertEquals("Second", broadcast.message().getText());
    assertEquals(Collections.singletonList("new"), broadcast.requiredPermissions());
  }

  @Test
  void rejectsNullPermissionsListAndEntries() {
    TextComponent message = new TextComponent("Hello");
    assertThrows(NullPointerException.class, () -> new ServerboundBroadcast(message, null));
    assertThrows(
      NullPointerException.class,
      () -> new ServerboundBroadcast(message, Collections.singletonList(null))
    );
  }

  @Test
  void dispatchesToBroadcastListener() {
    ServerboundBroadcast broadcast = new ServerboundBroadcast();
    AtomicReference<ServerboundBroadcast> received = new AtomicReference<>();
    broadcast.accept(new Serverbound() {
      @Override
      public void onBroadcast(ServerboundBroadcast packet) {
        received.set(packet);
      }
    });
    assertSame(broadcast, received.get());
  }
}
