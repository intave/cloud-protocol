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

import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class KickReasons {
  public static final String INTAVE_PREFIX = "intave.";
  public static final String BANNED = "multiplayer.disconnect.banned";
  public static final String BAN_EXPIRATION = "multiplayer.disconnect.banned.expiration";
  private static final DateTimeFormatter EXPIRY = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'", Locale.ROOT)
    .withZone(ZoneOffset.UTC);

  private KickReasons() {
  }

  public static TranslatableComponent ban(long expiresAtMillis) {
    TranslatableComponent reason = new TranslatableComponent(BANNED);
    String date = EXPIRY.format(Instant.ofEpochMilli(expiresAtMillis));
    reason.addExtra(new TranslatableComponent(BAN_EXPIRATION, new TextComponent(date)));
    return reason;
  }

  /** Resolves the key in the recipient's Intave locale, using the usual zero-based placeholders. */
  public static TranslatableComponent intave(String key, Object... arguments) {
    return new TranslatableComponent(INTAVE_PREFIX + key, arguments);
  }
}
