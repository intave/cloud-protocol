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

package ac.intave.cloud.protocol;

import com.google.common.collect.Maps;
import ac.intave.cloud.protocol.listener.Clientbound;
import ac.intave.cloud.protocol.listener.Serverbound;
import ac.intave.cloud.protocol.packets.ClientboundMitigation;
import ac.intave.cloud.protocol.packets.ClientboundSetTrustfactor;
import ac.intave.cloud.protocol.packets.ClientboundViolation;
import ac.intave.cloud.protocol.packets.ServerboundCommand;
import ac.intave.cloud.protocol.packets.ServerboundExceptionReport;
import ac.intave.cloud.protocol.packets.ServerboundReport;
import ac.intave.cloud.protocol.packets.ServerboundRequestTrustfactor;
import ac.intave.cloud.protocol.packets.ServerboundViolation;
import ac.intave.cloud.protocol.packets.base.*;
import ac.intave.cloud.protocol.packets.player.*;
import ac.intave.cloud.protocol.packets.sampling.ClientboundSetSamplingBufferSize;
import ac.intave.cloud.protocol.packets.sampling.ClientboundSetSamplingState;
import ac.intave.cloud.protocol.packets.sampling.ClientboundSampleReceipt;
import ac.intave.cloud.protocol.packets.sampling.ServerboundPassSample;
import ac.intave.cloud.protocol.packets.sampling.ServerboundPassPhysicsRecording;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class PacketRegistry {
  private static final Map<Direction, Map<Class<? extends Packet<?>>, String>> nameByPacket = Maps.newHashMap();
  private static final Map<Direction, Map<String, Class<? extends Packet<?>>>> packetByName = Maps.newEnumMap(Direction.class);
  private static final Map<Direction, Map<String, PacketSpecification>> specifications = Maps.newEnumMap(Direction.class);

  static {
    registerClientbound(ClientboundConfirmAttestations.class);
    registerClientbound(ClientboundDisconnect.class);
    registerClientbound(ClientboundMitigation.class);
    registerClientbound(ClientboundHello.class);
    registerClientbound(ClientboundSendMessage.class);
    registerClientbound(ClientboundSendActionbar.class);
    registerClientbound(ClientboundSetTrustfactor.class);
    registerClientbound(ClientboundViolation.class);
    registerClientbound(ClientboundKeepAlive.class);
    registerClientbound(ClientboundSetSamplingBufferSize.class);
    registerClientbound(ClientboundSetSamplingState.class);
    registerClientbound(ClientboundSampleReceipt.class);
    registerClientbound(ClientboundSetPacketLoggingState.class);
    registerClientbound(ClientboundSetPlayerId.class);
    registerClientbound(ClientboundClarifyUnknownPlayerId.class);
    registerClientbound(ClientboundRespondPlaytime.class);
    registerClientbound(ClientboundPlayerBanResult.class);
    registerClientbound(ClientboundBanSnapshot.class);
    registerClientbound(ClientboundBanUpdate.class);
    registerClientbound(ClientboundBanRemoval.class);
    registerClientbound(ClientboundPlayerInfoSuggestions.class);
    registerClientbound(ClientboundViolationHistoryResponse.class);
    registerClientbound(ClientboundRequestPermissions.class);
    registerClientbound(ClientboundEnvironmentRequest.class);
    registerClientbound(ClientboundDiagnosticsRequest.class);
    registerClientbound(ClientboundIncidentIdResponse.class);
    registerClientbound(ClientboundKickPlayer.class);
    registerClientbound(ClientboundPutObject.class);
    registerClientbound(ClientboundEraseObject.class);
    registerClientbound(ClientboundGetObject.class);
    registerClientbound(ClientboundListObjects.class);
    registerClientbound(ClientboundPlayerStoreGive.class);
    registerClientbound(ClientboundMessageChannels.class);

    registerServerbound(ServerboundConfirmEncryption.class);
    registerServerbound(ServerboundCommand.class);
    registerServerbound(ServerboundExceptionReport.class);
    registerServerbound(ServerboundReport.class);
    registerServerbound(ServerboundViolation.class);
    registerServerbound(ServerboundHello.class);
    registerServerbound(ServerboundPassPhysicsRecording.class);
    registerServerbound(ServerboundPassSample.class);
    registerServerbound(ServerboundPacketLog.class);
    registerServerbound(ServerboundPlayerLogin.class);
    registerServerbound(ServerboundSetPlayerVersion.class);
    registerServerbound(ServerboundMetadataUpdate.class);
    registerServerbound(ServerboundPlayerLogout.class);
    registerServerbound(ServerboundPlayerKeepAlive.class);
    registerServerbound(ServerboundKeepAlive.class);
    registerServerbound(ServerboundPlaytime.class);
    registerServerbound(ServerboundRequestPlaytime.class);
    registerServerbound(ServerboundPlayerBan.class);
    registerServerbound(ServerboundPlayerUnban.class);
    registerServerbound(ServerboundPlayerBanList.class);
    registerServerbound(ServerboundPlayerBanUpload.class);
    registerServerbound(ServerboundBanSnapshotRequest.class);
    registerServerbound(ServerboundBanMatch.class);
    registerServerbound(ServerboundPlayerInfoRequest.class);
    registerServerbound(ServerboundPlayerInfoSuggest.class);
    registerServerbound(ServerboundViolationHistoryRequest.class);
    registerServerbound(ServerboundRequestTrustfactor.class);
    registerServerbound(ServerboundPlayerPermissions.class);
    registerServerbound(ServerboundEnvironmentResponse.class);
    registerServerbound(ServerboundDiagnosticsResponse.class);
    registerServerbound(ServerboundIncidentIdRequest.class);
    registerServerbound(ServerboundPlayerKicked.class);
    registerServerbound(ServerboundSendObject.class);
    registerServerbound(ServerboundSendObjectList.class);
    registerServerbound(ServerboundPlayerStoreSet.class);
    registerServerbound(ServerboundPlayerStoreGet.class);
    registerServerbound(ServerboundBroadcast.class);
    registerServerbound(ServerboundICER.class);
    registerServerbound(ServerboundSetMessageChannels.class);
  }
  
  private static void registerClientbound(Class<? extends Packet<?>> packetClass) {
    register(Direction.CLIENTBOUND, packetClass);
  }

  private static void registerServerbound(Class<? extends Packet<?>> packetClass) {
    register(Direction.SERVERBOUND, packetClass);
  }

  private static void register(Direction direction, Class<? extends Packet<?>> packetClass) {
    try {
      Packet<?> packet = packetClass.newInstance();
      String packetName = packet.name();
      if (direction != packet.direction()) {
        throw new IllegalArgumentException("Packet " + packetName + " has wrong direction");
      }
      PacketSpecification packetSpecification = PacketSpecification.from(packet);
      nameByPacket.computeIfAbsent(direction, x -> new HashMap<>()).put(packetClass, packetName);
      packetByName.computeIfAbsent(direction, x -> new HashMap<>()).put(packetName, packetClass);
      specifications.computeIfAbsent(direction, x -> new HashMap<>()).put(packetName, packetSpecification);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public static Packet<?> fromName(Direction direction, String name) {
    Map<String, Class<? extends Packet<?>>> packets = packetByName.get(direction);
    Class<? extends Packet<?>> packetClass =
      packets == null ? null : packets.get(name);
    if (packetClass == null) {
      throw new IllegalArgumentException(
        "Unknown " + direction.name().toLowerCase() + " cloud packet name '"
          + name + "'; registered names are "
          + (packets == null ? "[]" : packets.keySet())
      );
    }
    try {
      return packetClass.newInstance();
    } catch (Exception e) {
      throw new IllegalStateException(
        "Unable to construct " + direction.name().toLowerCase()
          + " cloud packet '" + name + "' (" + packetClass.getName() + ")",
        e
      );
    }
  }

  public static String clientboundName(Class<? extends Packet<Clientbound>> packetClass) {
    return nameByPacket.get(Direction.CLIENTBOUND).get(packetClass);
  }

  public static String serverboundName(Class<? extends Packet<Serverbound>> packetClass) {
    return nameByPacket.get(Direction.SERVERBOUND).get(packetClass);
  }

  public static Set<String> packetNamesOf(Direction direction) {
    return new HashSet<>(packetByName.get(direction).keySet());
  }

  public static Packet<?> fromAssignedId(ProtocolSpecification protocol, Direction direction, int id) {
    Map<Integer, String> idToName = protocol.packetIdsOf(direction);
    String packetName = idToName == null ? null : idToName.get(id);
    if (packetName == null) {
      throw new IllegalArgumentException(
        "Unknown " + direction.name().toLowerCase() + " cloud packet id " + id
          + "; negotiated ids are " + (idToName == null ? "{}" : idToName)
      );
    }
    return fromName(direction, packetName);
  }

  public static Map<String, PacketSpecification> packetSpecsFor(Direction direction) {
    return specifications.computeIfAbsent(direction, x -> new HashMap<>());
  }
}
