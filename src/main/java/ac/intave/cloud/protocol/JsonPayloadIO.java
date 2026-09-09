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

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

final class JsonPayloadIO {
  private static final int MAX_LEGACY_BYTES = 65_535;
  private static final int MAX_JSON_BYTES = 50 * 1024 * 1024;

  private JsonPayloadIO() {
  }

  static void write(DataOutput output, String json) throws IOException {
    if (fitsLegacyEncoding(json)) {
      output.writeUTF(json);
      return;
    }

    // Avoid allocating the UTF-8 array when even the character count exceeds the limit.
    checkLength(json.length());
    byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
    checkLength(bytes.length);
    // A zero-length string cannot contain a JSON document, so it marks extended framing.
    output.writeShort(0);
    output.writeInt(bytes.length);
    output.write(bytes);
  }

  static String read(DataInput input) throws IOException {
    String legacy = input.readUTF();
    if (!legacy.isEmpty()) {
      return legacy;
    }

    int length = input.readInt();
    checkLength(length);
    byte[] bytes = new byte[length];
    input.readFully(bytes);
    return new String(bytes, StandardCharsets.UTF_8);
  }

  private static boolean fitsLegacyEncoding(String json) {
    int bytes = 0;
    for (int i = 0; i < json.length(); i++) {
      char character = json.charAt(i);
      // DataOutput.writeUTF uses modified UTF-8, including six bytes per surrogate pair.
      bytes += character >= 1 && character <= 0x7f ? 1 : character <= 0x7ff ? 2 : 3;
      if (bytes > MAX_LEGACY_BYTES) {
        return false;
      }
    }
    return true;
  }

  private static void checkLength(int length) throws IOException {
    if (length <= 0 || length > MAX_JSON_BYTES) {
      throw new IOException("JSON payload length " + length
        + " is outside the allowed range 1-" + MAX_JSON_BYTES);
    }
  }
}
