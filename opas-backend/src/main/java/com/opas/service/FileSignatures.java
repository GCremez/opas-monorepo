package com.opas.service;

import java.nio.charset.StandardCharsets;
import org.springframework.lang.Nullable;

/** Checks a file's first bytes ("magic bytes") against the type it was uploaded as. */
final class FileSignatures {

    private static final byte[] PDF = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] FTYP = "ftyp".getBytes(StandardCharsets.US_ASCII);

    private FileSignatures() {
    }

    static boolean matches(@Nullable String contentType, @Nullable byte[] head) {
        if (contentType == null || head == null || head.length == 0) {
            return false;
        }
        return switch (contentType) {
            case "application/pdf" -> startsWith(head, PDF, 0);
            case "image/jpeg" -> startsWith(head, JPEG, 0);
            case "image/png" -> startsWith(head, PNG, 0);
            // HEIF/HEIC: an ISO-BMFF box, "ftyp" at offset 4.
            case "image/heic" -> startsWith(head, FTYP, 4);
            // Plain text has no NUL bytes; binaries almost always do in their first bytes.
            case "text/plain" -> noNulBytes(head);
            default -> false;
        };
    }

    private static boolean startsWith(byte[] data, byte[] prefix, int offset) {
        if (data.length < offset + prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (data[offset + i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    private static boolean noNulBytes(byte[] data) {
        for (byte b : data) {
            if (b == 0) {
                return false;
            }
        }
        return true;
    }
}
