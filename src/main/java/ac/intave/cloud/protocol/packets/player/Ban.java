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
import ac.intave.cloud.protocol.Serializable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/** A ban and its inherited entries. The original account is first in every part. */
public final class Ban implements Serializable {
  public static final int MAX_PLAYERS = 128;
  private static final Pattern LOCALE = Pattern.compile("[a-zA-Z]{2,3}(?:[-_][a-zA-Z0-9]{2,8})*");

  private UUID id;
  private long expiresAtMillis;
  private List<Identity> players;
  private Map<UUID, String> languages;

  private Ban() {
  }

  public Ban(UUID id, long expiresAtMillis, List<Identity> players) {
    this(id, expiresAtMillis, players, Collections.emptyMap());
  }

  public Ban(UUID id, long expiresAtMillis, List<Identity> players, Map<UUID, String> languages) {
    set(id, expiresAtMillis, players, languages);
  }

  public static boolean validLocale(String locale) {
    return locale != null && locale.length() <= 32 && LOCALE.matcher(locale).matches();
  }

  private void set(UUID id, long expiresAtMillis, List<Identity> players, Map<UUID, String> languages) {
    if (id == null || expiresAtMillis <= 0) {
      throw new IllegalArgumentException("Invalid ban");
    }
    checkCount(players.size(), MAX_PLAYERS);
    Map<UUID, String> selected = new HashMap<>();
    for (Identity player : players) {
      if (player.id() == null || !ServerboundPlayerInfoRequest.validName(player.name())) {
        throw new IllegalArgumentException("Invalid banned player identity");
      }
      String language = languages.get(player.id());
      if (language != null) {
        if (!validLocale(language)) {
          throw new IllegalArgumentException("Invalid ban language");
        }
        selected.put(player.id(), language);
      }
    }
    this.id = id;
    this.expiresAtMillis = expiresAtMillis;
    this.players = Collections.unmodifiableList(new ArrayList<>(players));
    this.languages = selected;
  }

  /** Repeat the original account so any part can be processed independently. */
  public static List<Ban> split(UUID id, long expiresAtMillis, List<Identity> players) {
    return split(id, expiresAtMillis, players, Collections.emptyMap());
  }

  public static List<Ban> split(UUID id, long expiresAtMillis, List<Identity> players, Map<UUID, String> languages) {
    if (players.size() <= MAX_PLAYERS) {
      return Collections.singletonList(new Ban(id, expiresAtMillis, players, languages));
    }
    List<Ban> parts = new ArrayList<>();
    for (int start = 1; start < players.size();) {
      int end = Math.min(players.size(), start + MAX_PLAYERS - 1);
      List<Identity> part = new ArrayList<>(end - start + 1);
      part.add(players.get(0));
      part.addAll(players.subList(start, end));
      parts.add(new Ban(id, expiresAtMillis, part, languages));
      start = end;
    }
    return parts;
  }

  public UUID id() { return id; }
  public long expiresAtMillis() { return expiresAtMillis; }
  public List<Identity> players() { return players; }
  public Identity original() { return players.get(0); }
  public String language(UUID account) { return languages.get(account); }

  void requirePublicIdentities() {
    for (Identity player : players) {
      if (player.address() != null) {
        throw new IllegalArgumentException("Ban replies must not contain addresses");
      }
    }
  }

  @Override
  public void serialize(DataOutput out) {
    try {
      writeUuid(out, id);
      out.writeLong(expiresAtMillis);
      out.writeShort(players.size());
      for (Identity player : players) {
        writeUuid(out, player.id());
        out.writeUTF(player.name());
        out.writeUTF(languages.getOrDefault(player.id(), ""));
        byte[] address = player.address() == null ? null : player.address().getAddress();
        out.writeByte(address == null ? 0 : address.length);
        if (address != null) {
          out.write(address);
        }
      }
    } catch (IOException failure) {
      throw new IllegalStateException("Unable to serialize ban", failure);
    }
  }

  @Override
  public void deserialize(DataInput in) {
    deserialize(in, MAX_PLAYERS);
  }

  private void deserialize(DataInput in, int remaining) {
    try {
      UUID id = readUuid(in);
      long expiry = in.readLong();
      int size = in.readUnsignedShort();
      checkCount(size, remaining);
      List<Identity> players = new ArrayList<>(size);
      Map<UUID, String> languages = new HashMap<>();
      for (int i = 0; i < size; i++) {
        UUID player = readUuid(in);
        String name = in.readUTF();
        String language = in.readUTF();
        if (!language.isEmpty()) {
          String previous = languages.put(player, language);
          if (previous != null && !previous.equals(language)) {
            throw new IllegalArgumentException("Conflicting ban languages for one account");
          }
        }
        int length = in.readUnsignedByte();
        if (length != 0 && length != 4 && length != 16) {
          throw new IllegalArgumentException("Invalid address length");
        }
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        players.add(new Identity(player, name, length == 0 ? null : InetAddress.getByAddress(bytes)));
      }
      set(id, expiry, players, languages);
    } catch (IOException failure) {
      throw new IllegalStateException("Unable to deserialize ban", failure);
    }
  }

  public static Ban from(DataInput in) {
    Ban ban = new Ban();
    ban.deserialize(in);
    return ban;
  }

  static Ban from(DataInput in, int remaining) {
    Ban ban = new Ban();
    ban.deserialize(in, Math.min(MAX_PLAYERS, remaining));
    return ban;
  }

  private static void checkCount(int count, int limit) {
    if (count < 1 || count > limit) {
      throw new IllegalArgumentException("Invalid banned player count");
    }
  }

  private static UUID readUuid(DataInput in) throws IOException {
    return new UUID(in.readLong(), in.readLong());
  }

  private static void writeUuid(DataOutput out, UUID id) throws IOException {
    out.writeLong(id.getMostSignificantBits());
    out.writeLong(id.getLeastSignificantBits());
  }
}
