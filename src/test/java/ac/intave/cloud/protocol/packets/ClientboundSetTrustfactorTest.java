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

import static ac.intave.cloud.protocol.Direction.CLIENTBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class ClientboundSetTrustfactorTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    byte[] payload = jsonPayload("{\"id\":42,\"factor\":\"YELLOW\"}");
    return fixture(
      CLIENTBOUND, "SET_TRUSTFACTOR", "1", JSON, payload,
      packet -> {
        ClientboundSetTrustfactor trustfactor =
          (ClientboundSetTrustfactor) packet;
        assertEquals(42L, trustfactor.playerId());
        assertEquals("YELLOW", trustfactor.trustFactor());
      }
    );
  }
}
