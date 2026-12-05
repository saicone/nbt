package com.saicone.nbt;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.saicone.nbt.util.TagJson;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.saicone.nbt.TagAssertions.*;
import static org.junit.jupiter.api.Assertions.*;

public class TagJsonTest {

    private static final JsonObject JSON = new JsonObject();

    static {
        JSON.add("byte", new JsonPrimitive((byte) 1));
        JSON.add("short", new JsonPrimitive((short) 2));
        JSON.add("int", new JsonPrimitive((int) 3));
        JSON.add("long", new JsonPrimitive((long) 4));
        JSON.add("float", new JsonPrimitive((float) 5f));
        JSON.add("double", new JsonPrimitive((double) 6d));
        JSON.add("byte array", array((byte) 1, (byte) 2, (byte) 3, (byte) 4));
        JSON.add("string", new JsonPrimitive("test123"));
        JSON.add("integer list", array(1, 2, 3, 4));
        JSON.add("array list", array(array(1), array(2), array(3), array(4)));
        JSON.add("list list", array(array("1"), array("2"), array("3"), array("4")));
        JSON.add("compound list", array(object("test", new JsonPrimitive("asd")), object("number", new JsonPrimitive(1234)), object("list", array((short) 1234))));
        JSON.add("compound", object("test", object("list", array((short) 1234))));
        JSON.add("int array", array(1, 2, 3, 4));
        JSON.add("long array", array(1L, 2L, 3L, 4L));
    }

    private static JsonArray array(Number... numbers) {
        final JsonArray array = new JsonArray();
        for (Number number : numbers) {
            array.add(new JsonPrimitive(number));
        }
        return array;
    }

    private static JsonArray array(String... strings) {
        final JsonArray array = new JsonArray();
        for (String s : strings) {
            array.add(new JsonPrimitive(s));
        }
        return array;
    }

    private static JsonArray array(JsonElement... elements) {
        final JsonArray array = new JsonArray();
        for (JsonElement element : elements) {
            array.add(element);
        }
        return array;
    }

    private static JsonObject object(String key, JsonElement element) {
        final JsonObject object = new JsonObject();
        object.add(key, element);
        return object;
    }

    @Test
    public void testWrite() {
        final JsonElement element = TagJson.toJson(TagObjects.MAP);
        assertEquals(JSON, element);
    }

    @Test
    public void testRead() {
        final Map<String, Object> map = TagJson.fromJson(JSON);
        assertTagSimilar(TagObjects.MAP, map);
    }

    @Test
    public void testReadString() {
        final JsonElement element = JsonParser.parseString(
                "{\"byte\":1,\"short\":128,\"int\":100000,\"long\":2147483649,\"float\":0.5,\"double\":0.1,"
                + "\"byte array\":[1,2,3],\"int array\":[100000,200000],\"long array\":[3000000000,4000000000]}"
        );
        final Map<String, Object> map = TagJson.fromJson(element);

        assertTagEquals((byte) 1, map.get("byte"));
        assertTagEquals((short) 128, map.get("short"));
        assertTagEquals(100000, map.get("int"));
        assertTagEquals(2147483649L, map.get("long"));
        assertTagEquals(0.5f, map.get("float"));
        assertTagEquals(0.1d, map.get("double"));
        assertTagEquals(new byte[] { 1, 2, 3 }, map.get("byte array"));
        assertTagEquals(new int[] { 100000, 200000 }, map.get("int array"));
        assertTagEquals(new long[] { 3000000000L, 4000000000L }, map.get("long array"));
    }
}
