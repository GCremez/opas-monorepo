package com.opas.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class FileSignaturesTest {

    @Test
    void acceptsRealSignatures() {
        assertTrue(FileSignatures.matches("application/pdf", "%PDF-1.7".getBytes(StandardCharsets.US_ASCII)));
        assertTrue(FileSignatures.matches("image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0}));
        assertTrue(FileSignatures.matches("image/png",
                new byte[] {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0}));
        assertTrue(FileSignatures.matches("image/heic", new byte[] {0, 0, 0, 0x18, 'f', 't', 'y', 'p', 'h', 'e', 'i', 'c'}));
        assertTrue(FileSignatures.matches("text/plain", "Hei, tässä kirje".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void rejectsMismatches() {
        assertFalse(FileSignatures.matches("image/png", "<html><script>".getBytes(StandardCharsets.US_ASCII)));
        assertFalse(FileSignatures.matches("application/pdf", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}));
        assertFalse(FileSignatures.matches("text/plain", new byte[] {'M', 'Z', 0, 0}));
        assertFalse(FileSignatures.matches("image/jpeg", null));
        assertFalse(FileSignatures.matches("image/jpeg", new byte[0]));
        assertFalse(FileSignatures.matches("text/html", "<html>".getBytes(StandardCharsets.US_ASCII)));
    }
}
