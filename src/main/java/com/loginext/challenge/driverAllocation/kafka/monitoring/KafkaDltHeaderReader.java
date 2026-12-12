package com.loginext.challenge.driverAllocation.kafka.monitoring;

import org.apache.kafka.common.header.Headers;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class KafkaDltHeaderReader {

    private KafkaDltHeaderReader() {
    }

    public static String readString(
            Headers headers,
            String name) {

        var header = headers.lastHeader(name);

        if (header == null || header.value() == null) {
            return null;
        }

        return new String(
                header.value(),
                StandardCharsets.UTF_8
        );
    }

    public static Integer readInteger(
            Headers headers,
            String name) {

        var header = headers.lastHeader(name);

        if (header == null
                || header.value() == null
                || header.value().length != Integer.BYTES) {

            return null;
        }

        return ByteBuffer.wrap(header.value()).getInt();
    }

    public static Long readLong(
            Headers headers,
            String name) {

        var header = headers.lastHeader(name);

        if (header == null
                || header.value() == null
                || header.value().length != Long.BYTES) {

            return null;
        }

        return ByteBuffer.wrap(header.value()).getLong();
    }

    public static UUID readUuid(
            Headers headers,
            String name) {

        String value = readString(headers, name);

        if (value == null) {
            return null;
        }

        try {
            return UUID.fromString(value);

        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}