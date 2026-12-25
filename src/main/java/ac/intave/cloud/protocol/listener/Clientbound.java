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

package ac.intave.cloud.protocol.listener;

import ac.intave.cloud.protocol.Packet;
import ac.intave.cloud.protocol.packets.ClientboundMitigation;
import ac.intave.cloud.protocol.packets.ClientboundSetTrustfactor;
import ac.intave.cloud.protocol.packets.ClientboundViolation;
import ac.intave.cloud.protocol.packets.base.ClientboundConfirmAttestations;
import ac.intave.cloud.protocol.packets.base.ClientboundDisconnect;
import ac.intave.cloud.protocol.packets.base.ClientboundDiagnosticsRequest;
import ac.intave.cloud.protocol.packets.base.ClientboundEnvironmentRequest;
import ac.intave.cloud.protocol.packets.base.ClientboundEraseObject;
import ac.intave.cloud.protocol.packets.base.ClientboundGetObject;
import ac.intave.cloud.protocol.packets.base.ClientboundHello;
import ac.intave.cloud.protocol.packets.base.ClientboundIncidentIdResponse;
import ac.intave.cloud.protocol.packets.base.ClientboundKeepAlive;
import ac.intave.cloud.protocol.packets.base.ClientboundListObjects;
import ac.intave.cloud.protocol.packets.base.ClientboundPutObject;
import ac.intave.cloud.protocol.packets.player.ClientboundSetPacketLoggingState;
import ac.intave.cloud.protocol.packets.player.ClientboundClarifyUnknownPlayerId;
import ac.intave.cloud.protocol.packets.player.ClientboundKickPlayer;
import ac.intave.cloud.protocol.packets.player.ClientboundRequestPermissions;
import ac.intave.cloud.protocol.packets.player.ClientboundRespondPlaytime;
import ac.intave.cloud.protocol.packets.player.ClientboundBanSnapshot;
import ac.intave.cloud.protocol.packets.player.ClientboundBanUpdate;
import ac.intave.cloud.protocol.packets.player.ClientboundBanRemoval;
import ac.intave.cloud.protocol.packets.player.ClientboundPlayerBanResult;
import ac.intave.cloud.protocol.packets.player.ClientboundPlayerInfoSuggestions;
import ac.intave.cloud.protocol.packets.player.ClientboundViolationHistoryResponse;
import ac.intave.cloud.protocol.packets.player.ClientboundSendActionbar;
import ac.intave.cloud.protocol.packets.player.ClientboundSendMessage;
import ac.intave.cloud.protocol.packets.player.ClientboundSetPlayerId;
import ac.intave.cloud.protocol.packets.player.ClientboundMessageChannels;
import ac.intave.cloud.protocol.packets.player.ClientboundPlayerStoreGive;
import ac.intave.cloud.protocol.packets.sampling.ClientboundSampleReceipt;
import ac.intave.cloud.protocol.packets.sampling.ClientboundSetSamplingBufferSize;
import ac.intave.cloud.protocol.packets.sampling.ClientboundSetSamplingState;

public interface Clientbound extends PacketListener {

  @Override
  default void onSelect(Packet<?> packet) {
    if (packet instanceof ClientboundHello) {
      onClientHello((ClientboundHello) packet);
    } else if (packet instanceof ClientboundDisconnect) {
      onCloseConnection((ClientboundDisconnect) packet);
    } else if (packet instanceof ClientboundMitigation) {
      onMitigation((ClientboundMitigation) packet);
    } else if (packet instanceof ClientboundKeepAlive) {
      onKeepAlive((ClientboundKeepAlive) packet);
    } else if (packet instanceof ClientboundSetTrustfactor) {
      onSetTrustfactor((ClientboundSetTrustfactor) packet);
    } else if (packet instanceof ClientboundViolation) {
      onViolation((ClientboundViolation) packet);
    } else if (packet instanceof ClientboundSetSamplingBufferSize) {
      onSetSamplingBufferSize((ClientboundSetSamplingBufferSize) packet);
    } else if (packet instanceof ClientboundSetSamplingState) {
      onChangeSampling((ClientboundSetSamplingState) packet);
    } else if (packet instanceof ClientboundSampleReceipt) {
      onSampleReceipt((ClientboundSampleReceipt) packet);
    } else if (packet instanceof ClientboundSetPacketLoggingState) {
      onSetPacketLoggingState((ClientboundSetPacketLoggingState) packet);
    } else if (packet instanceof ClientboundConfirmAttestations) {
      onConfirmAttestations((ClientboundConfirmAttestations) packet);
    } else if (packet instanceof ClientboundClarifyUnknownPlayerId) {
      onClarifyUnknownPlayerId((ClientboundClarifyUnknownPlayerId) packet);
    } else if (packet instanceof ClientboundSetPlayerId) {
      onSetPlayerId((ClientboundSetPlayerId) packet);
    } else if (packet instanceof ClientboundMessageChannels) {
      onMessageChannels((ClientboundMessageChannels) packet);
    } else if (packet instanceof ClientboundPlayerStoreGive) {
      onGivePlayerStore((ClientboundPlayerStoreGive) packet);
    } else if (packet instanceof ClientboundSendMessage) {
      onSendMessage((ClientboundSendMessage) packet);
    } else if (packet instanceof ClientboundSendActionbar) {
      onSendActionbar((ClientboundSendActionbar) packet);
    } else if (packet instanceof ClientboundRespondPlaytime) {
      onRespondPlaytime((ClientboundRespondPlaytime) packet);
    } else if (packet instanceof ClientboundBanSnapshot) {
      onBanSnapshot((ClientboundBanSnapshot) packet);
    } else if (packet instanceof ClientboundBanUpdate) {
      onBanUpdate((ClientboundBanUpdate) packet);
    } else if (packet instanceof ClientboundBanRemoval) {
      onBanRemoval((ClientboundBanRemoval) packet);
    } else if (packet instanceof ClientboundPlayerBanResult) {
      onPlayerBanResult((ClientboundPlayerBanResult) packet);
    } else if (packet instanceof ClientboundPlayerInfoSuggestions) {
      onPlayerInfoSuggestions((ClientboundPlayerInfoSuggestions) packet);
    } else if (packet instanceof ClientboundViolationHistoryResponse) {
      onViolationHistoryResponse((ClientboundViolationHistoryResponse) packet);
    } else if (packet instanceof ClientboundRequestPermissions) {
      onRequestPermissions((ClientboundRequestPermissions) packet);
    } else if (packet instanceof ClientboundEnvironmentRequest) {
      onEnvironmentRequest((ClientboundEnvironmentRequest) packet);
    } else if (packet instanceof ClientboundDiagnosticsRequest) {
      onDiagnosticsRequest((ClientboundDiagnosticsRequest) packet);
    } else if (packet instanceof ClientboundIncidentIdResponse) {
      onIncidentIdResponse((ClientboundIncidentIdResponse) packet);
    } else if (packet instanceof ClientboundKickPlayer) {
      onKickPlayer((ClientboundKickPlayer) packet);
    } else if (packet instanceof ClientboundPutObject) {
      onPutObject((ClientboundPutObject) packet);
    } else if (packet instanceof ClientboundEraseObject) {
      onEraseObject((ClientboundEraseObject) packet);
    } else if (packet instanceof ClientboundGetObject) {
      onGetObject((ClientboundGetObject) packet);
    } else if (packet instanceof ClientboundListObjects) {
      onListObjects((ClientboundListObjects) packet);
    } else {
      onUncaught(packet);
    }
  }

  default void onConfirmAttestations(ClientboundConfirmAttestations packet) {
    onUncaught(packet);
  }

  default void onClarifyUnknownPlayerId(ClientboundClarifyUnknownPlayerId packet) {
    onUncaught(packet);
  }

  default void onSetPlayerId(ClientboundSetPlayerId packet) {
    onUncaught(packet);
  }

  default void onMessageChannels(ClientboundMessageChannels packet) {
    onUncaught(packet);
  }

  default void onGivePlayerStore(ClientboundPlayerStoreGive packet) {
    onUncaught(packet);
  }

  default void onClientHello(ClientboundHello packet) {
    onUncaught(packet);
  }

  default void onCloseConnection(ClientboundDisconnect packet) {
    onUncaught(packet);
  }

  default void onMitigation(ClientboundMitigation packet) {
    onUncaught(packet);
  }

  default void onKeepAlive(ClientboundKeepAlive packet) {
    onUncaught(packet);
  }

  default void onSetTrustfactor(ClientboundSetTrustfactor packet) {
    onUncaught(packet);
  }

  default void onViolation(ClientboundViolation packet) {
    onUncaught(packet);
  }

  default void onSetSamplingBufferSize(ClientboundSetSamplingBufferSize packet) {
    onUncaught(packet);
  }

  default void onChangeSampling(ClientboundSetSamplingState packet) {
    onUncaught(packet);
  }

  default void onSampleReceipt(ClientboundSampleReceipt packet) {
    onUncaught(packet);
  }

  default void onSetPacketLoggingState(ClientboundSetPacketLoggingState packet) {
    onUncaught(packet);
  }

  default void onSendMessage(ClientboundSendMessage packet) {
    onUncaught(packet);
  }

  default void onSendActionbar(ClientboundSendActionbar packet) {
    onUncaught(packet);
  }

  default void onRespondPlaytime(ClientboundRespondPlaytime packet) {
    onUncaught(packet);
  }

  default void onBanSnapshot(ClientboundBanSnapshot packet) {
    onUncaught(packet);
  }

  default void onBanUpdate(ClientboundBanUpdate packet) {
    onUncaught(packet);
  }

  default void onBanRemoval(ClientboundBanRemoval packet) {
    onUncaught(packet);
  }

  default void onPlayerBanResult(ClientboundPlayerBanResult packet) {
    onUncaught(packet);
  }

  default void onPlayerInfoSuggestions(ClientboundPlayerInfoSuggestions packet) {
    onUncaught(packet);
  }

  default void onViolationHistoryResponse(ClientboundViolationHistoryResponse packet) {
    onUncaught(packet);
  }

  default void onRequestPermissions(ClientboundRequestPermissions packet) {
    onUncaught(packet);
  }

  default void onEnvironmentRequest(ClientboundEnvironmentRequest packet) {
    onUncaught(packet);
  }

  default void onDiagnosticsRequest(ClientboundDiagnosticsRequest packet) {
    onUncaught(packet);
  }

  default void onIncidentIdResponse(ClientboundIncidentIdResponse packet) {
    onUncaught(packet);
  }

  default void onKickPlayer(ClientboundKickPlayer packet) {
    onUncaught(packet);
  }

  default void onPutObject(ClientboundPutObject packet) {
    onUncaught(packet);
  }

  default void onEraseObject(ClientboundEraseObject packet) {
    onUncaught(packet);
  }

  default void onGetObject(ClientboundGetObject packet) {
    onUncaught(packet);
  }

  default void onListObjects(ClientboundListObjects packet) {
    onUncaught(packet);
  }

  default void onUncaught(Packet<?> packet) {

  }
}
