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

import ac.intave.cloud.protocol.Direction;
import ac.intave.cloud.protocol.JsonPacket;
import ac.intave.cloud.protocol.listener.Clientbound;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class ClientboundDiagnosticsRequest extends JsonPacket<Clientbound> {
  public static final int MAX_SECTIONS = 32;
  public static final int MAX_SECTION_NAME_LENGTH = 64;
  public static final int MAX_ENTRIES_PER_SECTION = 1_000;
  public static final int MAX_RESPONSE_BYTES = 1024 * 1024;

  private UUID requestUuid;
  private List<String> sections = new ArrayList<>();
  private int maxEntriesPerSection;
  private int maxResponseBytes;

  public ClientboundDiagnosticsRequest() {
    super(Direction.CLIENTBOUND, "DIAGNOSTICS_REQUEST", "1");
  }

  public ClientboundDiagnosticsRequest(
    UUID requestUuid,
    Collection<String> sections,
    int maxEntriesPerSection,
    int maxResponseBytes
  ) {
    this();
    this.requestUuid = requestUuid;
    this.sections = validateSections(sections);
    this.maxEntriesPerSection = validateRange(
      "maxEntriesPerSection",
      maxEntriesPerSection,
      1,
      MAX_ENTRIES_PER_SECTION
    );
    this.maxResponseBytes = validateRange(
      "maxResponseBytes",
      maxResponseBytes,
      1,
      MAX_RESPONSE_BYTES
    );
  }

  @Override
  public void serialize(JsonWriter writer) {
    try {
      validate();
      writer.beginObject();
      writer.name("requestUuid").value(requestUuid.toString());
      writer.name("sections");
      writer.beginArray();
      for (String section : sections) {
        writer.value(section);
      }
      writer.endArray();
      writer.name("maxEntriesPerSection").value(maxEntriesPerSection);
      writer.name("maxResponseBytes").value(maxResponseBytes);
      writer.endObject();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to serialize diagnostics request packet", exception);
    }
  }

  @Override
  public void deserialize(JsonReader reader) {
    try {
      reader.beginObject();
      while (reader.hasNext()) {
        switch (reader.nextName()) {
          case "requestUuid":
            requestUuid = UUID.fromString(reader.nextString());
            break;
          case "sections":
            sections = new ArrayList<>();
            reader.beginArray();
            while (reader.hasNext()) {
              sections.add(reader.nextString());
            }
            reader.endArray();
            break;
          case "maxEntriesPerSection":
            maxEntriesPerSection = reader.nextInt();
            break;
          case "maxResponseBytes":
            maxResponseBytes = reader.nextInt();
            break;
          default:
            reader.skipValue();
            break;
        }
      }
      reader.endObject();
      validate();
    } catch (Exception exception) {
      throw new IllegalStateException("Unable to deserialize diagnostics request packet", exception);
    }
  }

  public UUID requestUuid() {
    return requestUuid;
  }

  public List<String> sections() {
    return sections;
  }

  public int maxEntriesPerSection() {
    return maxEntriesPerSection;
  }

  public int maxResponseBytes() {
    return maxResponseBytes;
  }

  private void validate() {
    if (requestUuid == null) {
      throw new IllegalArgumentException("requestUuid must not be null");
    }
    sections = validateSections(sections);
    validateRange(
      "maxEntriesPerSection",
      maxEntriesPerSection,
      1,
      MAX_ENTRIES_PER_SECTION
    );
    validateRange("maxResponseBytes", maxResponseBytes, 1, MAX_RESPONSE_BYTES);
  }

  private static List<String> validateSections(Collection<String> sections) {
    if (sections == null || sections.isEmpty()) {
      throw new IllegalArgumentException("At least one diagnostics section is required");
    }
    if (sections.size() > MAX_SECTIONS) {
      throw new IllegalArgumentException(
        "A diagnostics request supports at most " + MAX_SECTIONS + " sections"
      );
    }

    List<String> validated = new ArrayList<>(sections.size());
    Set<String> distinct = new HashSet<>();
    for (String section : sections) {
      if (section == null || section.isEmpty()) {
        throw new IllegalArgumentException("Diagnostics section names must not be empty");
      }
      if (section.length() > MAX_SECTION_NAME_LENGTH) {
        throw new IllegalArgumentException(
          "Diagnostics section names must not exceed "
            + MAX_SECTION_NAME_LENGTH + " characters"
        );
      }
      if (!distinct.add(section)) {
        throw new IllegalArgumentException("Duplicate diagnostics section: " + section);
      }
      validated.add(section);
    }
    return validated;
  }

  private static int validateRange(String name, int value, int minimum, int maximum) {
    if (value < minimum || value > maximum) {
      throw new IllegalArgumentException(
        name + " must be between " + minimum + " and " + maximum
      );
    }
    return value;
  }
}
