package com.opas.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.opas.config.WeakPasswordException;
import org.junit.jupiter.api.Test;

class PasswordPolicyTest {

    private final PasswordPolicy offline = new PasswordPolicy(false, "http://unused/");

    @Test
    void rejectsGuessablePasswords() {
        assertTrue(PasswordPolicy.isGuessable("12345678", null));
        assertTrue(PasswordPolicy.isGuessable("Password123", null));
        assertTrue(PasswordPolicy.isGuessable("salasana1", null));
        assertTrue(PasswordPolicy.isGuessable("aaaaaaaa", null));
        assertTrue(PasswordPolicy.isGuessable("abababab", null));
        assertTrue(PasswordPolicy.isGuessable("23456789", null));
        assertTrue(PasswordPolicy.isGuessable("hgfedcba", null));
        assertTrue(PasswordPolicy.isGuessable("matti2024!", "matti@example.com"));
    }

    @Test
    void acceptsReasonablePasswords() {
        assertFalse(PasswordPolicy.isGuessable("kahvi-ja-pulla-7", "matti@example.com"));
        assertDoesNotThrow(() -> offline.check("Tunturi#Lumi42", "salau@example.com"));
    }

    @Test
    void checkThrowsWeakPassword() {
        assertThrows(WeakPasswordException.class, () -> offline.check("qwerty123", "a@b.fi"));
        assertThrows(WeakPasswordException.class, () -> offline.check(null, "a@b.fi"));
    }

    @Test
    void breachCheckFailsOpenWhenServiceIsUnreachable() {
        PasswordPolicy unreachable = new PasswordPolicy(true, "http://127.0.0.1:9/range/");
        assertFalse(unreachable.isBreached("anything-at-all"));
    }
}
