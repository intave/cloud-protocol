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
import ac.intave.cloud.protocol.packets.ServerboundCommand;
import ac.intave.cloud.protocol.packets.ServerboundExceptionReport;
import ac.intave.cloud.protocol.packets.ServerboundRequestTrustfactor;
import ac.intave.cloud.protocol.packets.ServerboundViolation;
import ac.intave.cloud.protocol.packets.base.ServerboundConfirmEncryption;
import ac.intave.cloud.protocol.packets.base.ServerboundDiagnosticsResponse;
import ac.intave.cloud.protocol.packets.base.ServerboundEnvironmentResponse;
import ac.intave.cloud.protocol.packets.base.ServerboundHello;
import ac.intave.cloud.protocol.packets.base.ServerboundIncidentIdRequest;
import ac.intave.cloud.protocol.packets.base.ServerboundKeepAlive;
import ac.intave.cloud.protocol.packets.base.ServerboundSendObject;
import ac.intave.cloud.protocol.packets.base.ServerboundSendObjectList;
import ac.intave.cloud.protocol.packets.player.ServerboundBroadcast;
import ac.intave.cloud.protocol.packets.player.ServerboundSetMessageChannels;
import ac.intave.cloud.protocol.packets.player.ServerboundICER;
import ac.intave.cloud.protocol.packets.player.ServerboundMetadataUpdate;
import ac.intave.cloud.protocol.packets.player.ServerboundPacketLog;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerKeepAlive;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerKicked;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerLogin;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerLogout;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerPermissions;
import ac.intave.cloud.protocol.packets.player.ServerboundPlaytime;
import ac.intave.cloud.protocol.packets.player.ServerboundRequestPlaytime;
import ac.intave.cloud.protocol.packets.player.ServerboundSetPlayerVersion;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerBan;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerBanList;
import ac.intave.cloud.protocol.packets.player.ServerboundBanSnapshotRequest;
import ac.intave.cloud.protocol.packets.player.ServerboundBanMatch;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerBanUpload;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerUnban;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerInfoRequest;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerInfoSuggest;
import ac.intave.cloud.protocol.packets.player.ServerboundViolationHistoryRequest;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerStoreGet;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerStoreSet;
import ac.intave.cloud.protocol.packets.sampling.ServerboundPassPhysicsRecording;
import ac.intave.cloud.protocol.packets.sampling.ServerboundPassSample;

public interface Serverbound extends PacketListener {
  @Override
  default void onSelect(Packet<?> packet) {
    if (packet instanceof ServerboundConfirmEncryption) {
      onConfirmEncryption((ServerboundConfirmEncryption)packet);
    } else if (packet instanceof ServerboundCommand) {
      onCommand((ServerboundCommand) packet);
    } else if (packet instanceof ServerboundExceptionReport) {
      onExceptionReport((ServerboundExceptionReport) packet);
    } else if (packet instanceof ServerboundHello) {
      onHello((ServerboundHello)packet);
    } else if (packet instanceof ServerboundKeepAlive) {
      onKeepAlive((ServerboundKeepAlive) packet);
    } else if (packet instanceof ServerboundPlayerLogin) {
      onPlayerLogin((ServerboundPlayerLogin) packet);
    } else if (packet instanceof ServerboundSetPlayerVersion) {
      onSetPlayerVersion((ServerboundSetPlayerVersion) packet);
    } else if (packet instanceof ServerboundMetadataUpdate) {
      onMetadataUpdate((ServerboundMetadataUpdate) packet);
    } else if (packet instanceof ServerboundPlayerLogout) {
      onPlayerLogout((ServerboundPlayerLogout) packet);
    } else if (packet instanceof ServerboundPlayerKeepAlive) {
      onPlayerKeepAlive((ServerboundPlayerKeepAlive) packet);
    } else if (packet instanceof ServerboundPassPhysicsRecording) {
      onPassPhysicsRecording((ServerboundPassPhysicsRecording) packet);
    } else if (packet instanceof ServerboundPassSample) {
      onPassSample((ServerboundPassSample) packet);
    } else if (packet instanceof ServerboundPacketLog) {
      onPacketLog((ServerboundPacketLog) packet);
    } else if (packet instanceof ServerboundPlaytime) {
      onPlaytime((ServerboundPlaytime) packet);
    } else if (packet instanceof ServerboundRequestPlaytime) {
      onRequestPlaytime((ServerboundRequestPlaytime) packet);
    } else if (packet instanceof ServerboundPlayerBan) {
      onPlayerBan((ServerboundPlayerBan) packet);
    } else if (packet instanceof ServerboundPlayerUnban) {
      onPlayerUnban((ServerboundPlayerUnban) packet);
    } else if (packet instanceof ServerboundPlayerBanList) {
      onPlayerBanList((ServerboundPlayerBanList) packet);
    } else if (packet instanceof ServerboundBanSnapshotRequest) {
      onBanSnapshotRequest((ServerboundBanSnapshotRequest) packet);
    } else if (packet instanceof ServerboundBanMatch) {
      onBanMatch((ServerboundBanMatch) packet);
    } else if (packet instanceof ServerboundPlayerBanUpload) {
      onPlayerBanUpload((ServerboundPlayerBanUpload) packet);
    } else if (packet instanceof ServerboundPlayerInfoRequest) {
      onPlayerInfoRequest((ServerboundPlayerInfoRequest) packet);
    } else if (packet instanceof ServerboundPlayerInfoSuggest) {
      onPlayerInfoSuggest((ServerboundPlayerInfoSuggest) packet);
    } else if (packet instanceof ServerboundViolationHistoryRequest) {
      onViolationHistoryRequest((ServerboundViolationHistoryRequest) packet);
    } else if (packet instanceof ServerboundRequestTrustfactor) {
      onRequestTrustfactor((ServerboundRequestTrustfactor) packet);
    } else if (packet instanceof ServerboundViolation) {
      onViolation((ServerboundViolation) packet);
    } else if (packet instanceof ServerboundPlayerPermissions) {
      onPlayerPermissions((ServerboundPlayerPermissions) packet);
    } else if (packet instanceof ServerboundEnvironmentResponse) {
      onEnvironmentResponse((ServerboundEnvironmentResponse) packet);
    } else if (packet instanceof ServerboundDiagnosticsResponse) {
      onDiagnosticsResponse((ServerboundDiagnosticsResponse) packet);
    } else if (packet instanceof ServerboundIncidentIdRequest) {
      onIncidentIdRequest((ServerboundIncidentIdRequest) packet);
    } else if (packet instanceof ServerboundPlayerKicked) {
      onPlayerKicked((ServerboundPlayerKicked) packet);
    } else if (packet instanceof ServerboundSendObject) {
      onSendObject((ServerboundSendObject) packet);
    } else if (packet instanceof ServerboundSendObjectList) {
      onSendObjectList((ServerboundSendObjectList) packet);
    } else if (packet instanceof ServerboundPlayerStoreSet) {
      onSetPlayerStore((ServerboundPlayerStoreSet) packet);
    } else if (packet instanceof ServerboundPlayerStoreGet) {
      onGetPlayerStore((ServerboundPlayerStoreGet) packet);
    } else if (packet instanceof ServerboundBroadcast) {
      onBroadcast((ServerboundBroadcast) packet);
    } else if (packet instanceof ServerboundSetMessageChannels) {
      onSetMessageChannels((ServerboundSetMessageChannels) packet);
    } else if (packet instanceof ServerboundICER) {
      onICER((ServerboundICER) packet);
    } else {
      onUncaught(packet);
    }
  }

  default void onHello(ServerboundHello packet) {

  }

  default void onConfirmEncryption(ServerboundConfirmEncryption packet) {

  }

  default void onCommand(ServerboundCommand packet) {

  }

  default void onExceptionReport(ServerboundExceptionReport packet) {

  }

  default void onKeepAlive(ServerboundKeepAlive packet) {

  }

  default void onPlayerLogin(ServerboundPlayerLogin packet) {

  }

  default void onSetPlayerVersion(ServerboundSetPlayerVersion packet) {

  }

  default void onMetadataUpdate(ServerboundMetadataUpdate packet) {

  }

  default void onPlayerLogout(ServerboundPlayerLogout packet) {

  }

  default void onPlayerKeepAlive(ServerboundPlayerKeepAlive packet) {

  }

  default void onPassPhysicsRecording(ServerboundPassPhysicsRecording packet) {

  }

  default void onPassSample(ServerboundPassSample packet) {

  }

  default void onPacketLog(ServerboundPacketLog packet) {

  }

  default void onPlaytime(ServerboundPlaytime packet) {

  }

  default void onRequestPlaytime(ServerboundRequestPlaytime packet) {

  }

  default void onPlayerBan(ServerboundPlayerBan packet) {
  }

  default void onPlayerUnban(ServerboundPlayerUnban packet) {
  }

  default void onPlayerBanList(ServerboundPlayerBanList packet) {
  }

  default void onBanSnapshotRequest(ServerboundBanSnapshotRequest packet) {
  }

  default void onBanMatch(ServerboundBanMatch packet) {
  }

  default void onPlayerBanUpload(ServerboundPlayerBanUpload packet) {
  }

  default void onPlayerInfoRequest(ServerboundPlayerInfoRequest packet) {
  }

  default void onPlayerInfoSuggest(ServerboundPlayerInfoSuggest packet) {
  }

  default void onViolationHistoryRequest(ServerboundViolationHistoryRequest packet) {

  }

  default void onRequestTrustfactor(ServerboundRequestTrustfactor packet) {

  }

  default void onViolation(ServerboundViolation packet) {

  }

  default void onPlayerPermissions(ServerboundPlayerPermissions packet) {

  }

  default void onEnvironmentResponse(ServerboundEnvironmentResponse packet) {

  }

  default void onDiagnosticsResponse(ServerboundDiagnosticsResponse packet) {

  }

  default void onIncidentIdRequest(ServerboundIncidentIdRequest packet) {

  }

  default void onPlayerKicked(ServerboundPlayerKicked packet) {

  }

  default void onSendObject(ServerboundSendObject packet) {

  }

  default void onSendObjectList(ServerboundSendObjectList packet) {

  }

  default void onSetPlayerStore(ServerboundPlayerStoreSet packet) {

  }

  default void onGetPlayerStore(ServerboundPlayerStoreGet packet) {

  }

  default void onBroadcast(ServerboundBroadcast packet) {

  }

  default void onSetMessageChannels(ServerboundSetMessageChannels packet) {
  }

  default void onICER(ServerboundICER packet) {

  }
}
