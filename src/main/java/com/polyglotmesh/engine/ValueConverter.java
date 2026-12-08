package com.polyglotmesh.engine;

import org.graalvm.polyglot.Value;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ValueConverter {

    private static final int MAX_DEPTH = 6;

    private ValueConverter() {
    }

    public static Object toJson(Value value) {
        try {
            return toJson(value, 0);
        } catch (Exception ex) {
            return value == null ? null : value.toString();
        }
    }

    private static Object toJson(Value value, int depth) {
        if (value == null || value.isNull()) {
            return null;
        }
        if (depth > MAX_DEPTH) {
            return value.toString();
        }
        if (value.isBoolean()) {
            return value.asBoolean();
        }
        if (value.isNumber()) {
            if (value.fitsInInt()) {
                return value.asInt();
            }
            if (value.fitsInLong()) {
                return value.asLong();
            }
            return value.asDouble();
        }
        if (value.isString()) {
            return value.asString();
        }
        if (value.hasArrayElements()) {
            long size = value.getArraySize();
            List<Object> list = new ArrayList<>();
            long limit = Math.min(size, 100);
            for (long i = 0; i < limit; i++) {
                list.add(toJson(value.getArrayElement(i), depth + 1));
            }
            return list;
        }
        if (value.hasHashEntries()) {
            Map<String, Object> map = new LinkedHashMap<>();
            Value keys = value.getHashKeysIterator();
            long count = 0;
            while (keys.hasIteratorNextElement()) {
                if (count++ >= 50) {
                    break;
                }
                Value key = keys.getIteratorNextElement();
                map.put(keyToString(key), toJson(value.getHashValue(key), depth + 1));
            }
            return map;
        }
        if (value.hasMembers()) {
            Map<String, Object> map = new LinkedHashMap<>();
            int count = 0;
            for (String key : value.getMemberKeys()) {
                if (count++ >= 50) {
                    break;
                }
                map.put(key, toJson(value.getMember(key), depth + 1));
            }
            return map;
        }
        return value.toString();
    }

    private static String keyToString(Value key) {
        if (key == null || key.isNull()) {
            return "null";
        }
        if (key.isString()) {
            return key.asString();
        }
        return key.toString();
    }
}