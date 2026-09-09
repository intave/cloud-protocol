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

package ac.intave.cloud.protocol.packets.base;

import ac.intave.cloud.protocol.packets.base.environment.EnvironmentPlayer;
import ac.intave.cloud.protocol.packets.base.environment.EnvironmentPlugin;
import ac.intave.cloud.protocol.packets.base.environment.EnvironmentStats;
import ac.intave.cloud.protocol.packets.base.environment.EnvironmentWorld;
import ac.intave.cloud.protocol.listener.Serverbound;
import ac.intave.cloud.protocol.packets.PacketSerializationTest;
import org.junit.jupiter.api.Test;

import com.google.gson.stream.JsonReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.StringReader;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static ac.intave.cloud.protocol.Direction.SERVERBOUND;
import static ac.intave.cloud.protocol.TransferMode.JSON;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class ServerboundEnvironmentResponseTest extends PacketSerializationTest {
  private static final String VIA_VERSION_SHA256 =
    "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
  private static final String PROTOCOL_LIB_SHA256 =
    "abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789";
  private static final UUID SECOND_PLAYER_ID =
    UUID.fromString("87654321-4321-8765-cba9-876543210fed");
  private static final UUID OVERWORLD_ID =
    UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final UUID NETHER_ID =
    UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

  @Override
  protected PacketFixture fixture() {
    return fixture(
      SERVERBOUND,
      "ENVIRONMENT_RESPONSE",
      "1",
      JSON,
      attestedJsonPayload(
        "{\"serverVersion\":\"1.21.4\",\"plugins\":["
          + "{\"name\":\"ViaVersion\",\"version\":\"5.2.1\",\"sha256\":\""
          + VIA_VERSION_SHA256 + "\",\"classSha256s\":{}},"
          + "{\"name\":\"ProtocolLib\",\"version\":\"5.3.0\",\"sha256\":\""
          + PROTOCOL_LIB_SHA256 + "\",\"classSha256s\":{}}],"
          + "\"onlinePlayers\":["
          + "{\"id\":\"" + PLAYER_UUID + "\",\"name\":\"CloudPlayer\",\"gameMode\":\"SURVIVAL\"},"
          + "{\"id\":\"" + SECOND_PLAYER_ID + "\",\"name\":\"OtherPlayer\",\"gameMode\":\"CREATIVE\"}],"
          + "\"loadedWorlds\":["
          + "{\"id\":\"" + OVERWORLD_ID + "\",\"name\":\"world\"},"
          + "{\"id\":\"" + NETHER_ID + "\",\"name\":\"world_nether\"}],"
          + "\"stats\":{"
          + "\"uptimeMillis\":7200000,\"maxPlayers\":100,\"tps\":19.98,"
          + "\"usedMemoryBytes\":536870912,\"maxMemoryBytes\":2147483648,"
          + "\"availableProcessors\":8,\"availableDiskSpaceBytes\":107374182400},"
          + "\"requestUuid\":\"" + REQUEST_UUID + "\"}"
      ),
      packet -> {
        ServerboundEnvironmentResponse response =
          (ServerboundEnvironmentResponse) packet;
        assertAttestation(packet);
        assertEquals("1.21.4", response.serverVersion());
        assertEquals(
          Arrays.asList(
            new EnvironmentPlugin("ViaVersion", "5.2.1", VIA_VERSION_SHA256, new HashMap<>()),
            new EnvironmentPlugin("ProtocolLib", "5.3.0", PROTOCOL_LIB_SHA256, new HashMap<>())
          ),
          response.plugins()
        );
        assertEquals(
          Arrays.asList(
            new EnvironmentPlayer(PLAYER_UUID, "CloudPlayer", "SURVIVAL"),
            new EnvironmentPlayer(SECOND_PLAYER_ID, "OtherPlayer", "CREATIVE")
          ),
          response.onlinePlayers()
        );
        assertEquals(
          Arrays.asList(
            new EnvironmentWorld(OVERWORLD_ID, "world"),
            new EnvironmentWorld(NETHER_ID, "world_nether")
          ),
          response.loadedWorlds()
        );
        assertEquals(
          new EnvironmentStats(
            7_200_000L,
            100,
            19.98,
            536_870_912L,
            2_147_483_648L,
            8,
            107_374_182_400L
          ),
          response.stats()
        );
        assertEquals(REQUEST_UUID, response.requestUuid());
        assertEquals(0, response.chunkIndex());
        assertEquals(1, response.chunkCount());
      }
    );
  }

  @Test
  void roundTripsChunkMetadataAndAttestations() {
    ServerboundEnvironmentResponse response = new ServerboundEnvironmentResponse(
      "1.21.4", Collections.singletonList(new EnvironmentPlugin("Example", "1", "", new HashMap<>())),
      Collections.emptyList(), Collections.emptyList(), null, REQUEST_UUID, 2, 3
    );
    response.setIdempotencyToken(IDEMPOTENCY_TOKEN);
    response.setRequestId(REQUEST_ID);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    response.serialize(new DataOutputStream(bytes));
    ServerboundEnvironmentResponse decoded = new ServerboundEnvironmentResponse();
    decoded.deserialize(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray())));
    assertEquals(2, decoded.chunkIndex());
    assertEquals(3, decoded.chunkCount());
    assertEquals(REQUEST_UUID, decoded.requestUuid());
    assertEquals(response.plugins(), decoded.plugins());
    assertAttestation(decoded);
  }

  @Test
  void rejectsInvalidChunkCoordinatesOnConstructionAndDecode() {
    for (int[] coordinates : new int[][] {{-1, 2}, {0, 0}, {0, -1}, {2, 2}}) {
      assertThrows(IllegalArgumentException.class, () -> new ServerboundEnvironmentResponse(
        "1.21.4", Collections.emptyList(), Collections.emptyList(), Collections.emptyList(),
        null, REQUEST_UUID, coordinates[0], coordinates[1]
      ));
      String json = "{\"chunkIndex\":" + coordinates[0] + ",\"chunkCount\":" + coordinates[1] + "}";
      assertThrows(IllegalStateException.class, () -> new ServerboundEnvironmentResponse()
        .deserializeAttested(new JsonReader(new StringReader(json))));
    }
  }

  @Test
  void dispatchesToEnvironmentResponseListener() {
    ServerboundEnvironmentResponse response = new ServerboundEnvironmentResponse(
      "1.21.4",
	    Collections.singletonList(
		    new EnvironmentPlugin("ViaVersion", "5.2.1", VIA_VERSION_SHA256, new HashMap<>())
	    ),
      REQUEST_UUID
    );
    AtomicReference<ServerboundEnvironmentResponse> dispatched = new AtomicReference<>();

    response.accept(new Serverbound() {
      @Override
      public void onEnvironmentResponse(ServerboundEnvironmentResponse packet) {
        dispatched.set(packet);
      }
    });

    assertSame(response, dispatched.get());
  }
}
