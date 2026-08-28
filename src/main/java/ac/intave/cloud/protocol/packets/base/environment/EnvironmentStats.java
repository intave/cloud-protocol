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

package ac.intave.cloud.protocol.packets.base.environment;

import ac.intave.cloud.protocol.JsonSerializable;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.util.Objects;

public final class EnvironmentStats implements JsonSerializable {
  private long uptimeMillis;
  private int maxPlayers;
  private double tps;
  private long usedMemoryBytes;
  private long maxMemoryBytes;
  private int availableProcessors;
  private long availableDiskSpaceBytes;

  private EnvironmentStats() {
  }

  public EnvironmentStats(
    long uptimeMillis,
    int maxPlayers,
    double tps,
    long usedMemoryBytes,
    long maxMemoryBytes,
    int availableProcessors
  ) {
    this(
      uptimeMillis,
      maxPlayers,
      tps,
      usedMemoryBytes,
      maxMemoryBytes,
      availableProcessors,
      0L
    );
  }

  public EnvironmentStats(
    long uptimeMillis,
    int maxPlayers,
    double tps,
    long usedMemoryBytes,
    long maxMemoryBytes,
    int availableProcessors,
    long availableDiskSpaceBytes
  ) {
    this.uptimeMillis = uptimeMillis;
    this.maxPlayers = maxPlayers;
    this.tps = tps;
    this.usedMemoryBytes = usedMemoryBytes;
    this.maxMemoryBytes = maxMemoryBytes;
    this.availableProcessors = availableProcessors;
    this.availableDiskSpaceBytes = availableDiskSpaceBytes;
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      writer.beginObject();
      writer.name("uptimeMillis").value(uptimeMillis);
      writer.name("maxPlayers").value(maxPlayers);
      writer.name("tps").value(tps);
      writer.name("usedMemoryBytes").value(usedMemoryBytes);
      writer.name("maxMemoryBytes").value(maxMemoryBytes);
      writer.name("availableProcessors").value(availableProcessors);
      writer.name("availableDiskSpaceBytes").value(availableDiskSpaceBytes);
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize environment stats", exception);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "uptimeMillis":
            uptimeMillis = reader.nextLong();
            break;
          case "maxPlayers":
            maxPlayers = reader.nextInt();
            break;
          case "tps":
            tps = reader.nextDouble();
            break;
          case "usedMemoryBytes":
            usedMemoryBytes = reader.nextLong();
            break;
          case "maxMemoryBytes":
            maxMemoryBytes = reader.nextLong();
            break;
          case "availableProcessors":
            availableProcessors = reader.nextInt();
            break;
          case "availableDiskSpaceBytes":
            availableDiskSpaceBytes = reader.nextLong();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize environment stats", exception);
    }
  }

  public long uptimeMillis() {
    return uptimeMillis;
  }

  public int maxPlayers() {
    return maxPlayers;
  }

  public double tps() {
    return tps;
  }

  public long usedMemoryBytes() {
    return usedMemoryBytes;
  }

  public long maxMemoryBytes() {
    return maxMemoryBytes;
  }

  public int availableProcessors() {
    return availableProcessors;
  }

  public long availableDiskSpaceBytes() {
    return availableDiskSpaceBytes;
  }

  public static EnvironmentStats from(JsonReader reader) {
    EnvironmentStats stats = new EnvironmentStats();
    stats.deserialize(reader);
    return stats;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }
    if (!(object instanceof EnvironmentStats)) {
      return false;
    }
    EnvironmentStats stats = (EnvironmentStats) object;
    return uptimeMillis == stats.uptimeMillis
      && maxPlayers == stats.maxPlayers
      && Double.compare(tps, stats.tps) == 0
      && usedMemoryBytes == stats.usedMemoryBytes
      && maxMemoryBytes == stats.maxMemoryBytes
      && availableProcessors == stats.availableProcessors
      && availableDiskSpaceBytes == stats.availableDiskSpaceBytes;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
      uptimeMillis,
      maxPlayers,
      tps,
      usedMemoryBytes,
      maxMemoryBytes,
      availableProcessors,
      availableDiskSpaceBytes
    );
  }
}
