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
import ac.intave.cloud.protocol.packets.ServerboundViolation;
import ac.intave.cloud.protocol.packets.base.ServerboundConfirmEncryption;
import ac.intave.cloud.protocol.packets.base.ServerboundHello;
import ac.intave.cloud.protocol.packets.base.ServerboundKeepAlive;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerLogin;
import ac.intave.cloud.protocol.packets.player.ServerboundPlayerLogout;
import ac.intave.cloud.protocol.packets.player.ServerboundPlaytime;
import ac.intave.cloud.protocol.packets.sampling.ServerboundPassPhysicsRecording;
import ac.intave.cloud.protocol.packets.sampling.ServerboundPassSample;

public interface Serverbound extends PacketListener {
  @Override
  default void onSelect(Packet<?> packet) {
    if (packet instanceof ServerboundConfirmEncryption) {
      onConfirmEncryption((ServerboundConfirmEncryption)packet);
    } else if (packet instanceof ServerboundHello) {
      onHello((ServerboundHello)packet);
    } else if (packet instanceof ServerboundKeepAlive) {
      onKeepAlive((ServerboundKeepAlive) packet);
    } else if (packet instanceof ServerboundPlayerLogin) {
      onPlayerLogin((ServerboundPlayerLogin) packet);
    } else if (packet instanceof ServerboundPlayerLogout) {
      onPlayerLogout((ServerboundPlayerLogout) packet);
    } else if (packet instanceof ServerboundPassPhysicsRecording) {
      onPassPhysicsRecording((ServerboundPassPhysicsRecording) packet);
    } else if (packet instanceof ServerboundPassSample) {
      onPassSample((ServerboundPassSample) packet);
    } else if (packet instanceof ServerboundPlaytime) {
      onPlaytime((ServerboundPlaytime) packet);
    } else if (packet instanceof ServerboundViolation) {
      onViolation((ServerboundViolation) packet);
    } else {
      onUncaught(packet);
    }
  }

  default void onHello(ServerboundHello packet) {

  }

  default void onConfirmEncryption(ServerboundConfirmEncryption packet) {

  }

  default void onKeepAlive(ServerboundKeepAlive packet) {

  }

  default void onPlayerLogin(ServerboundPlayerLogin packet) {

  }

  default void onPlayerLogout(ServerboundPlayerLogout packet) {

  }

  default void onPassPhysicsRecording(ServerboundPassPhysicsRecording packet) {

  }

  default void onPassSample(ServerboundPassSample packet) {

  }

  default void onPlaytime(ServerboundPlaytime packet) {

  }

  default void onViolation(ServerboundViolation packet) {

  }
}
