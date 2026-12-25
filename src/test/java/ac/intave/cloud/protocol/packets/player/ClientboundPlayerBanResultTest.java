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

import ac.intave.cloud.protocol.Identity;
import ac.intave.cloud.protocol.PacketSpecification;
import ac.intave.cloud.protocol.TransferMode;
import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import ac.intave.cloud.protocol.packets.player.ClientboundPlayerBanResult.Status;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.net.InetAddress;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.BINARY;
import static org.junit.jupiter.api.Assertions.*;

final class ClientboundPlayerBanResultTest extends PacketSerializationTest {
  private final Identity alice = new Identity(PLAYER_UUID, "Alice");
  private final Identity bob = new Identity(REQUEST_UUID, "Bob");

  @Override
  protected PacketFixture fixture() {
    byte[] data = binaryPayload(out -> {
      out.writeUTF("LISTED");
      writeUuid(out, TRANSMISSION_ID);
      out.writeLong(1900000000000L);
      out.writeShort(2);
      writeUuid(out, PLAYER_UUID);
      out.writeUTF("Alice");
      out.writeUTF("de_DE");
      out.writeByte(0);
      writeUuid(out, REQUEST_UUID);
      out.writeUTF("Bob");
      out.writeUTF("");
      out.writeByte(0);
    });
    return fixture(CLIENTBOUND, "PLAYER_BAN_RESULT", "3", BINARY, data, packet -> {
      ClientboundPlayerBanResult result = (ClientboundPlayerBanResult) packet;
      assertEquals(Status.LISTED, result.status());
      assertEquals(TRANSMISSION_ID, result.ban().id());
      assertEquals(1900000000000L, result.ban().expiresAtMillis());
      assertEquals(Arrays.asList(alice, bob), result.ban().players());
      assertEquals("de_DE", result.ban().language(alice.id()));
      assertNull(result.ban().language(bob.id()));
      assertNull(result.target());
    });
  }

  @Test
  void roundTripsAllCommandOutcomesAndDispatchesToConsoleHandler() {
    Ban single = new Ban(TRANSMISSION_ID, 1, Collections.singletonList(alice));
    Ban linked = new Ban(TRANSMISSION_ID, 1, Arrays.asList(alice, bob));
    for (ClientboundPlayerBanResult packet : Arrays.asList(
      new ClientboundPlayerBanResult(Status.BANNED, single),
      new ClientboundPlayerBanResult(Status.BANNED_WITH_IP, single),
      new ClientboundPlayerBanResult(Status.LIST_CONTINUATION, linked),
      new ClientboundPlayerBanResult(Status.UNBANNED, "Alice"),
      new ClientboundPlayerBanResult(Status.NOT_FOUND, PLAYER_UUID.toString()),
      new ClientboundPlayerBanResult(Status.MULTIPLE_ACCOUNTS, "Alice"),
      new ClientboundPlayerBanResult(Status.MULTIPLE_BANS, "Bob"),
      new ClientboundPlayerBanResult(Status.EMPTY),
      new ClientboundPlayerBanResult(Status.PLAYER_OFFLINE),
      new ClientboundPlayerBanResult(Status.MISSING_UUID))) {
      ClientboundPlayerBanResult decoded = decode(binaryPayload(packet::serialize));
      assertEquals(packet.status(), decoded.status());
      assertEquals(packet.target(), decoded.target());
      if (packet.ban() != null) assertEquals(packet.ban().players(), decoded.ban().players());
      else assertNull(decoded.ban());
      AtomicReference<ClientboundPlayerBanResult> result = new AtomicReference<>();
      decoded.accept(new Clientbound() {
        @Override public void onPlayerBanResult(ClientboundPlayerBanResult reply) { result.set(reply); }
      });
      assertSame(decoded, result.get());
    }
  }

  @Test
  void rejectsWrongPayloadsAndAddressesInEitherDirection() throws Exception {
    assertFalse(PacketSpecification.from(new ClientboundPlayerBanResult())
      .compatibleWith(new PacketSpecification("1", TransferMode.JSON)));
    assertThrows(IllegalArgumentException.class, () -> new ClientboundPlayerBanResult(Status.BANNED));
    assertThrows(IllegalArgumentException.class, () -> new ClientboundPlayerBanResult(Status.EMPTY, "Alice"));
    assertThrows(IllegalArgumentException.class, () -> new ClientboundPlayerBanResult(Status.UNBANNED, "bad name"));
    Identity withIp = new Identity(REQUEST_UUID, "Bob", InetAddress.getLoopbackAddress());
    Ban privateBan = new Ban(TRANSMISSION_ID, 1, Arrays.asList(alice, withIp));
    assertThrows(IllegalArgumentException.class, () -> new ClientboundPlayerBanResult(Status.LISTED, privateBan));
    assertThrows(IllegalArgumentException.class, () -> decode(binaryPayload(out -> {
      out.writeUTF("LISTED");
      privateBan.serialize(out);
    })));
  }

  private ClientboundPlayerBanResult decode(byte[] bytes) {
    ClientboundPlayerBanResult result = new ClientboundPlayerBanResult();
    result.deserialize(new DataInputStream(new ByteArrayInputStream(bytes)));
    return result;
  }
}
