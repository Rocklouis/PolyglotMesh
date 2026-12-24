package com.polyglotmesh.engine;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.graalvm.polyglot.Value;

public final class ValueConverter {

    private static final int MAX_DEPTH = 6;
    private static final int MAX_COLLECTION_SIZE = 100;

    private ValueConverter() {
    }

    public static Object toJava(Value value) {
        return convert(value, 0);
    }

    private static Object convert(Value value, int depth) {

        if (value == null || value.isNull()) {
            return null;
        }

        if (depth >= MAX_DEPTH) {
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
            List<Object> result = new ArrayList<>();

            long size = Math.min(
                    value.getArraySize(),
                    MAX_COLLECTION_SIZE
            );

            for (long i = 0; i < size; i++) {
                result.add(
                        convert(value.getArrayElement(i), depth + 1)
                );
            }

            return result;
        }

        if (value.hasHashEntries()) {
            Map<String, Object> result = new LinkedHashMap<>();
            Value keys = value.getHashKeysIterator();

            int count = 0;

            while (keys.hasIteratorNextElement()
                    && count < MAX_COLLECTION_SIZE) {

                Value key = keys.getIteratorNextElement();

                result.put(
                        keyToString(key),
                        convert(value.getHashValue(key), depth + 1)
                );

                count++;
            }

            return result;
        }

        if (value.hasMembers()) {
            Map<String, Object> result = new LinkedHashMap<>();
            int count = 0;

            for (String key : value.getMemberKeys()) {

                if (count++ >= MAX_COLLECTION_SIZE) {
                    break;
                }

                result.put(
                        key,
                        convert(value.getMember(key), depth + 1)
                );
            }

            return result;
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
