package com.saicone.nbt.io;

import com.saicone.nbt.TagObjects;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.saicone.nbt.TagAssertions.*;
import static org.junit.jupiter.api.Assertions.*;

public class TagReaderTest {

    private static Object read(String snbt) {
        return TagReader.fromString(snbt);
    }

    private static String quoted(String body) {
        return '"' + body + '"';
    }

    @Test
    public void testBooleans() {
        assertEquals((byte) 1, read("true"));
        assertEquals((byte) 0, read("false"));
        assertEquals((byte) 1, read("bool(true)"));
        assertEquals((byte) 1, read("bool(5)"));
        assertEquals((byte) 0, read("bool(0)"));
    }

    @Test
    public void testByte() {
        assertEquals((byte) 127, read("127B"));
        assertEquals((byte) -128, read("-128b"));
        assertEquals((byte) -1, read("-1sb"));
        assertEquals((byte) -1, read("0xFFub"));
    }

    @Test
    public void testShort() {
        assertEquals((short) 5, read("5s"));
        assertEquals((short) 32767, read("32767S"));
        assertEquals((short) 256, read("256us"));
        assertEquals((short) -1, read("-1ss"));
        assertEquals((short) -1, read("0xFFFFs"));
    }

    @Test
    public void testInt() {
        assertEquals(-123456, read("-123456"));
        assertEquals(2147483647, read("2147483647i"));
        assertEquals(2147483647, read("2147483647I"));
        assertEquals(2989, read("0xbad"));
        assertEquals(51966, read("0xCAFE"));
        assertEquals(5, read("0b101"));
        assertEquals(4091, read("0xFFb"));
        assertEquals(57005, read("0xdead"));
        assertEquals(-1, read("0xFFFFFFFF"));
    }

    @Test
    public void testLong() {
        assertEquals(Long.MIN_VALUE, read("-9223372036854775808l"));
        assertEquals(928145L, read("928145l"));
        assertEquals(4294967295L, read("4294967295L"));
        assertEquals(1L, read("1ul"));
        assertEquals(-1L, read("18446744073709551615ul"));
    }

    @Test
    public void testFloat() {
        assertEquals(0.5f, read(".5f"));
        assertEquals(1.0f, read("1.F"));
        assertEquals(1e-9f, read("1e-9f"));
        assertEquals(3e8f, read("3e8F"));
        assertEquals(600031f, read("600031f"));
        assertEquals(12.345f, read("1_2.3_4__5f"));
    }

    @Test
    public void testDouble() {
        assertEquals(0.5, read(".5"));
        assertEquals(12.0, read("12."));
        assertEquals(128.0, read("128d"));
        assertEquals(5.5, read("5.5d"));
        assertEquals(99.99, read("99.99D"));
        assertEquals(1e9, read("1e9"));
        assertEquals(12e34, read("1_2e3_4"));
    }

    @Test
    public void testRadix() {
        assertEquals(9, read("0b10_01"));
        assertEquals(43981, read("0xAB_CD"));
    }

    @Test
    public void testSignedness() {
        assertEquals((short) -1, read("65535us"));
        assertEquals((byte) 1, read("1ub"));
        assertEquals((byte) -16, read("-16sb"));
        assertEquals((byte) -16, read("240uB"));
        assertEquals((short) 15, read("15sS"));
        assertEquals((short) 15, read("15Us"));
    }

    @Test
    public void testStrings() {
        assertEquals("some-string", read("some-string"));
        assertEquals("Hello \"World\"!", read("\"Hello \\\"World\\\"!\""));
        assertEquals("Hello \"World\"!", read("'Hello \"World\"!'"));
        assertEquals("Hello 'World'!", read("'Hello \\'World\\'!'"));
        assertEquals("Hello 'World'!", read("\"Hello 'World'!\""));
    }

    @Test
    public void testEscapes() {
        assertEquals("\b", read(quoted("\\b")));
        assertEquals("\f", read(quoted("\\f")));
        assertEquals("\n", read(quoted("\\n")));
        assertEquals("\r", read(quoted("\\r")));
        assertEquals(" ", read(quoted("\\s")));
        assertEquals("\t", read(quoted("\\t")));
        assertEquals("\\", read(quoted("\\\\")));
        assertEquals("'", read(quoted("\\'")));
        assertEquals("\"", read(quoted("\\\"")));
        assertEquals("B", read(quoted("\\x42")));
        assertEquals("\u2604", read(quoted("\\u2604")));
        assertEquals(Character.toString(0x51020), read(quoted("\\U00051020")));
        assertEquals("\u2603", read(quoted("\\N{Snowman}")));
    }

    @Test
    public void testUuid() {
        assertTagEquals(
                new int[] { -132296786, 2112623056, -1486552928, -920753162 },
                read("uuid(\"f81d4fae-7dec-11d0-a765-00a0c91e6bf6\")")
        );
        assertTagEquals(
                new int[] { -132296786, 2112623056, -1486552928, -920753162 },
                read("uuid('f81d4fae-7dec-11d0-a765-00a0c91e6bf6')")
        );
        assertTagEquals(
                Map.of("id", new int[] { -132296786, 2112623056, -1486552928, -920753162 }),
                read("{id:uuid(\"f81d4fae-7dec-11d0-a765-00a0c91e6bf6\")}")
        );
        assertThrows(RuntimeException.class, () -> read("uuid(\"not-a-uuid\")"));
    }

    @Test
    public void testArrays() {
        assertTagEquals(new byte[] { 127, 0, 0 }, read("[B;127b,0b,0b]"));
        assertTagEquals(new int[] { 12345678, 2147483647 }, read("[I;12345678,2147483647i]"));
        assertTagEquals(new int[] { 1, 2, 3 }, read("[I;1b,2s,3i]"));
        assertTagEquals(new long[] { 12345678L, 6789101112L }, read("[L;12345678l,6789101112l]"));
        assertTagEquals(new long[] { 1L, 2L, 3L, 4L }, read("[L;1b,2s,3i,4l]"));
    }

    @Test
    public void testLists() {
        assertTagEquals(List.of(), read("[]"));
        assertTagEquals(List.of((byte) 1, (byte) 2, (byte) 3, (byte) 4), read("[1b,2b,3b,4b]"));
        assertTagEquals(
                List.of(
                        List.of((byte) 1, (byte) 2, (byte) 3),
                        List.of((short) 1, (short) 2, (short) 3, (short) 4)
                ),
                read("[[1b,2b,3b],[1s,2s,3s,4s]]")
        );
    }

    @Test
    public void testHeterogeneousLists() {
        assertTagEquals(List.of((byte) 1, "abc"), read("[1b,\"abc\"]"));
        assertTagEquals(
                List.of(Map.of("a", 1), Map.of("", 2)),
                read("[{a:1},2]")
        );
    }

    @Test
    public void testCompounds() {
        assertTagEquals(Map.of(), read("{}"));
        assertTagEquals(Map.of("value", (byte) 1), read("{value:1b}"));
        assertTagEquals(
                Map.of("key", Map.of("nested", List.of((short) 1234))),
                read("{key:{nested:[1234s]}}")
        );
    }

    @Test
    public void testRead() {
        final Map<String, Object> map = TagReader.fromString(TagObjects.SNBT_READ);
        assertTagEquals(TagObjects.MAP, map);
    }
}
