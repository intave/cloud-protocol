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

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

final class ServerboundPlayerPermissionsTest extends PacketSerializationTest {
  @Override
  protected PacketFixture fixture() {
    return fixture(
      SERVERBOUND,
      "PLAYER_PERMISSIONS",
      "1",
      JSON,
      attestedJsonPayload(
        "{\"playerId\":42,\"opLevel\":1,\"permissions\":["
          + "\"intave.notify\",\"intave.admin\"],\"requestUuid\":\""
          + REQUEST_UUID + "\"}"
      ),
      packet -> {
        ServerboundPlayerPermissions permissions =
          (ServerboundPlayerPermissions) packet;
        assertAttestation(packet);
        assertEquals(42L, permissions.playerId());
        assertEquals(1, permissions.opLevel());
        assertEquals(
          Arrays.asList("intave.notify", "intave.admin"),
          permissions.permissions()
        );
        assertEquals(REQUEST_UUID, permissions.requestUuid());
      }
    );
  }

  @Test
  void dispatchesToPlayerPermissionsListener() {
    ServerboundPlayerPermissions permissions = new ServerboundPlayerPermissions(
      42L,
      1,
      Arrays.asList("intave.notify", "intave.admin"),
      REQUEST_UUID
    );
    AtomicReference<ServerboundPlayerPermissions> dispatched =
      new AtomicReference<>();

    permissions.accept(new Serverbound() {
      @Override
      public void onPlayerPermissions(ServerboundPlayerPermissions packet) {
        dispatched.set(packet);
      }
    });

    assertSame(permissions, dispatched.get());
  }
}
