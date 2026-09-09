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

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

final class JsonSerializableTest {
  @Test
  void preservesLegacyModifiedUtfEncodingIncludingItsMaximumLength() throws IOException {
    for (String value : Arrays.asList("", "hello\u0000\u00e4\u4e16\ud83d\ude00", repeat("a", 65_533),
      repeat("\u0800", 21_844) + "a")) {
      String json = json(value);
      ByteArrayOutputStream legacy = new ByteArrayOutputStream();
      new DataOutputStream(legacy).writeUTF(json);

      assertArrayEquals(legacy.toByteArray(), encode(value));
      assertEquals(value, decode(legacy.toByteArray()));
    }
  }

  @Test
  void roundTripsExtendedUtf8AtTheBoundaryAndAtTheReportedSize() throws IOException {
    for (String value : Arrays.asList(repeat("a", 65_534), repeat("\u0800", 21_845),
      repeat("\ud83d\ude00", 12_000), repeat("a", 3_730_636))) {
      byte[] encoded = encode(value);
      DataInputStream input = new DataInputStream(new ByteArrayInputStream(encoded));
      assertEquals(0, input.readUnsignedShort());
      byte[] expected = json(value).getBytes(StandardCharsets.UTF_8);
      assertEquals(expected.length, input.readInt());
      byte[] actual = new byte[expected.length];
      input.readFully(actual);
      assertArrayEquals(expected, actual);
      assertEquals(-1, input.read());
      assertEquals(value, decode(encoded));
    }
  }

  @Test
  void rejectsInvalidExtendedLengthsBeforeReadingPayload() throws IOException {
    for (int length : new int[] {-1, 0, 50 * 1024 * 1024 + 1, Integer.MAX_VALUE}) {
      UncheckedIOException failure = assertThrows(UncheckedIOException.class,
        () -> decode(extendedPayload(length, new byte[0])));
      assertTrue(failure.getCause().getMessage().contains("length " + length));
    }
  }

  @Test
  void rejectsTruncatedExtendedPayload() throws IOException {
    UncheckedIOException failure = assertThrows(UncheckedIOException.class,
      () -> decode(extendedPayload(100, "{}".getBytes(StandardCharsets.UTF_8))));
    assertInstanceOf(EOFException.class, failure.getCause());
  }

  @Test
  void consumesOnlyItsPayloadWhenValuesAreConcatenated() throws IOException {
    String largeValue = repeat("\u00e4", 40_000);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    DataOutputStream output = new DataOutputStream(bytes);
    new Value("first").serialize(output);
    new Value(largeValue).serialize(output);
    new Value("last").serialize(output);
    output.writeByte(0xff);

    DataInputStream input = new DataInputStream(new ByteArrayInputStream(bytes.toByteArray()));
    for (String expected : Arrays.asList("first", largeValue, "last")) {
      Value actual = new Value(null);
      actual.deserialize(input);
      assertEquals(expected, actual.value);
    }
    assertEquals(0xff, input.readUnsignedByte());
    assertEquals(-1, input.read());
  }

  private static byte[] encode(String value) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    new Value(value).serialize(new DataOutputStream(bytes));
    return bytes.toByteArray();
  }

  private static String decode(byte[] bytes) {
    Value value = new Value(null);
    value.deserialize(new DataInputStream(new ByteArrayInputStream(bytes)));
    return value.value;
  }

  private static byte[] extendedPayload(int length, byte[] payload) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    DataOutputStream output = new DataOutputStream(bytes);
    output.writeShort(0);
    output.writeInt(length);
    output.write(payload);
    return bytes.toByteArray();
  }

  private static String json(String value) throws IOException {
    StringWriter string = new StringWriter();
    try (JsonWriter writer = new JsonWriter(string)) {
      writer.value(value);
    }
    return string.toString();
  }

  private static String repeat(String value, int count) {
    StringBuilder result = new StringBuilder(value.length() * count);
    for (int i = 0; i < count; i++) {
      result.append(value);
    }
    return result.toString();
  }

  private static final class Value implements JsonSerializable {
    private String value;

    private Value(String value) {
      this.value = value;
    }

    @Override
    public void serialize(JsonWriter writer) {
      try {
        writer.value(value);
      } catch (IOException exception) {
        throw new UncheckedIOException(exception);
      }
    }

    @Override
    public void deserialize(JsonReader reader) {
      try {
        value = reader.nextString();
      } catch (IOException exception) {
        throw new UncheckedIOException(exception);
      }
    }
  }
}
