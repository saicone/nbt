package com.saicone.nbt.io;

import com.saicone.nbt.TagObjects;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TagWriterTest {

    private static String write(Object object) {
        return TagWriter.toString(object);
    }

    @Test
    public void testPrimitives() {
        assertEquals("1b", write((byte) 1));
        assertEquals("-128b", write((byte) -128));
        assertEquals("2s", write((short) 2));
        assertEquals("-32768s", write((short) -32768));
        assertEquals("3", write(3));
        assertEquals("-2147483648", write(Integer.MIN_VALUE));
        assertEquals("4l", write(4L));
        assertEquals("-9223372036854775808l", write(Long.MIN_VALUE));
        assertEquals("5.0f", write(5.0f));
        assertEquals("1.5f", write(1.5f));
        assertEquals("6.0", write(6.0d));
        assertEquals("1.5", write(1.5d));
        assertEquals("true", write(true));
        assertEquals("false", write(false));
    }

    @Test
    public void testStrings() {
        assertEquals("\"hello\"", write("hello"));
        assertEquals("\"some-string\"", write("some-string"));
        assertEquals("\"a\\nb\"", write("a\nb"));
        assertEquals("\"a\\tb\"", write("a\tb"));
        assertEquals("\"a\\rb\"", write("a\rb"));
        assertEquals("\"a\\bb\"", write("a\bb"));
        assertEquals("\"a\\fb\"", write("a\fb"));
        assertEquals("\"a\\\"b\"", write("a\"b"));
        assertEquals("\"a\\\\b\"", write("a\\b"));
        assertEquals("\"a'b\"", write("a'b"));
    }

    @Test
    public void testArrays() {
        assertEquals("[B;1B,2B,3B]", write(new byte[] { 1, 2, 3 }));
        assertEquals("[I;1,2,3]", write(new int[] { 1, 2, 3 }));
        assertEquals("[L;1L,2L,3L]", write(new long[] { 1L, 2L, 3L }));
    }

    @Test
    public void testLists() {
        assertEquals("[]", write(List.of()));
        assertEquals("[1b,2b,3b]", write(List.of((byte) 1, (byte) 2, (byte) 3)));
        assertEquals("[[1b,2b],[1s,2s]]", write(List.of(
                List.of((byte) 1, (byte) 2),
                List.of((short) 1, (short) 2)
        )));
    }

    @Test
    public void testCompounds() {
        assertEquals("{}", write(Map.of()));

        final Map<String, Object> map = new LinkedHashMap<>();
        map.put("byte", (byte) 1);
        map.put("int", 2);
        map.put("key with spaces", "value");
        map.put("key:with:colons", 3);
        assertEquals("{byte:1b,int:2,\"key with spaces\":\"value\",\"key:with:colons\":3}", write(map));
    }

    @Test
    public void testNested() {
        final Map<String, Object> inner = new LinkedHashMap<>();
        inner.put("list", List.of((short) 1234));

        final Map<String, Object> outer = new LinkedHashMap<>();
        outer.put("test", inner);

        assertEquals("{test:{list:[1234s]}}", write(outer));
    }

    @Test
    public void testWrite() {
        final String snbt = TagWriter.toString(TagObjects.MAP);
        assertEquals(TagObjects.SNBT_WRITE, snbt);
    }
}
