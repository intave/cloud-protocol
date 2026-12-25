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
import ac.intave.cloud.protocol.listener.Serverbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.BINARY;
import static org.junit.jupiter.api.Assertions.*;

final class ServerboundPlayerBanUploadTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] data = attestedBinaryPayload(out -> {
      out.writeShort(2);
      writeUuid(out, TRANSMISSION_ID);
      out.writeLong(1900000000000L);
      out.writeShort(2);
      writeUuid(out, PLAYER_UUID);
      out.writeUTF("Alice");
      out.writeUTF("de_DE");
      out.writeByte(4);
      out.write(new byte[]{(byte)192, 0, 2, 1});
      writeUuid(out, REQUEST_UUID);
      out.writeUTF("Bob");
      out.writeUTF("ja_jp");
      out.writeByte(16);
      out.write(new byte[]{32, 1, 13, (byte)184, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1});
      writeUuid(out, REQUEST_UUID);
      out.writeLong(1899999999000L);
      out.writeShort(1);
      writeUuid(out, PLAYER_UUID);
      out.writeUTF("Alice");
      out.writeUTF("");
      out.writeByte(0);
    });
    return fixture(SERVERBOUND, "PLAYER_BAN_UPLOAD", "2", BINARY, data, packet -> {
      assertAttestation(packet);
      ServerboundPlayerBanUpload request = (ServerboundPlayerBanUpload) packet;
      assertEquals(2, request.bans().size());
      Ban ban = request.bans().get(0);
      assertEquals(TRANSMISSION_ID, ban.id());
      assertEquals(1900000000000L, ban.expiresAtMillis());
      assertEquals(PLAYER_UUID, ban.players().get(0).id());
      assertEquals("de_DE", ban.language(PLAYER_UUID));
      assertEquals("ja_jp", ban.language(REQUEST_UUID));
      assertNull(request.bans().get(1).language(PLAYER_UUID));
      assertEquals("192.0.2.1", ban.players().get(0).address().getHostAddress());
      assertEquals("Bob", ban.players().get(1).name());
      assertEquals(16, ban.players().get(1).address().getAddress().length);
      assertNull(request.bans().get(1).players().get(0).address());
      AtomicReference<ServerboundPlayerBanUpload> received = new AtomicReference<>();
      request.accept(new Serverbound() {
        @Override public void onPlayerBanUpload(ServerboundPlayerBanUpload upload) { received.set(upload); }
      });
      assertSame(request, received.get());
    });
  }

  @Test
  void sharesTheStandaloneBanCodecAndRepeatsOnlyTheOriginalAcrossParts() {
    Identity alice = new Identity(PLAYER_UUID, "Alice");
    List<Identity> players = new ArrayList<>();
    players.add(alice);
    for (int i = 0; i < Ban.MAX_PLAYERS; i++) {
      players.add(new Identity(new UUID(1, i), "Bob" + i));
    }
    UUID last = players.get(Ban.MAX_PLAYERS).id();
    HashMap<UUID, String> languages = new HashMap<>();
    languages.put(PLAYER_UUID, "de_DE");
    languages.put(last, "ja_jp");
    List<Ban> parts = Ban.split(TRANSMISSION_ID, 123, players, languages);
    assertEquals(2, parts.size());
    assertEquals(Ban.MAX_PLAYERS, parts.get(0).players().size());
    assertEquals(Arrays.asList(alice, players.get(Ban.MAX_PLAYERS)), parts.get(1).players());
    for (Ban part : parts) {
      Ban decoded = Ban.from(new DataInputStream(new ByteArrayInputStream(binaryPayload(part::serialize))));
      assertEquals(TRANSMISSION_ID, decoded.id());
      assertEquals(123, decoded.expiresAtMillis());
      assertEquals(alice, decoded.original());
      assertEquals("de_DE", decoded.language(PLAYER_UUID));
      assertEquals(part == parts.get(0) ? null : "ja_jp", decoded.language(last));
      assertEquals(part.players(), decoded.players());
      assertThrows(UnsupportedOperationException.class, () -> decoded.players().clear());
    }
    assertThrows(IllegalArgumentException.class, () -> new ServerboundPlayerBanUpload().deserializeAttested(
      new DataInputStream(new ByteArrayInputStream(binaryPayload(out -> {
        out.writeShort(2);
        for (Ban part : parts) {
          part.serialize(out);
        }
      })))));
  }

  @Test
  void rejectsInvalidCountsNamesAndAddresses() {
    Identity alice = new Identity(PLAYER_UUID, "Alice");
    Ban ban = new Ban(TRANSMISSION_ID, 1L, Collections.nCopies(ServerboundPlayerBanUpload.MAX_PLAYERS, alice));
    assertThrows(IllegalArgumentException.class, () -> new ServerboundPlayerBanUpload(Arrays.asList(ban, ban)));
    assertThrows(IllegalArgumentException.class, () -> new Ban(TRANSMISSION_ID, 1L, Collections.emptyList()));
    assertThrows(IllegalArgumentException.class, () -> new Ban(TRANSMISSION_ID, 0L, Collections.singletonList(alice)));
    for (Identity invalid : Arrays.asList(new Identity("Unknown"), new Identity(PLAYER_UUID, "bad name"))) {
      assertThrows(IllegalArgumentException.class, () -> new Ban(UUID.randomUUID(), 1L, Collections.singletonList(invalid)));
    }
    for (byte[] bytes : Arrays.asList(new byte[]{0, 0}, new byte[]{0, (byte)129}, binaryPayload(out -> {
      out.writeShort(1);
      writeUuid(out, TRANSMISSION_ID);
      out.writeLong(1L);
      out.writeShort(1);
      writeUuid(out, PLAYER_UUID);
      out.writeUTF("Alice");
      out.writeUTF("");
      out.writeByte(7);
    }))) {
      assertThrows(IllegalArgumentException.class, () ->
        new ServerboundPlayerBanUpload().deserializeAttested(new DataInputStream(new ByteArrayInputStream(bytes))));
    }
  }
}
