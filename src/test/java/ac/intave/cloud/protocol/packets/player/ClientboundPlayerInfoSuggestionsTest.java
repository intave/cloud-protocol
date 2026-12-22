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
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ClientboundPlayerInfoSuggestionsTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = jsonPayload("{\"playerId\":42,\"requestUuid\":\"" + REQUEST_UUID + "\",\"names\":[\"Alice\",\"Alina\"]}");
    return fixture(CLIENTBOUND, "PLAYER_INFO_SUGGESTIONS", "1", JSON, payload, packet -> {
      ClientboundPlayerInfoSuggestions search = (ClientboundPlayerInfoSuggestions) packet;
      assertEquals(42, search.playerId());
      assertEquals(REQUEST_UUID, search.requestUuid());
      assertEquals(Arrays.asList("Alice", "Alina"), search.names());
    });
  }

  @Test
  void dispatchesToListener() {
    ClientboundPlayerInfoSuggestions search = new ClientboundPlayerInfoSuggestions();
    AtomicReference<ClientboundPlayerInfoSuggestions> result = new AtomicReference<>();
    search.accept(new Clientbound() {
      @Override public void onPlayerInfoSuggestions(ClientboundPlayerInfoSuggestions packet) {
        result.set(packet);
      }
    });
    assertSame(search, result.get());
  }
}
