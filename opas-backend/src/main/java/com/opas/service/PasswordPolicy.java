package com.opas.service;

import com.opas.config.WeakPasswordException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

/**
 * Rejects passwords that are easy to guess: very common ones, simple patterns, ones built
 * from the email address, and ones found in known data breaches (Have I Been Pwned).
 *
 * <p>The breach check uses k-anonymity: only the first 5 characters of the password's
 * SHA-1 hash leave the server, never the password or its full hash. If the service is
 * slow or down, the check is skipped rather than blocking sign-up.
 */
@Component
public class PasswordPolicy {

    private static final Logger log = LoggerFactory.getLogger(PasswordPolicy.class);

    /** Common choices that still pass an 8-character minimum. */
    static final Set<String> COMMON = Set.of(
            "12345678", "123456789", "1234567890", "12345678910", "87654321", "11111111", "00000000",
            "password", "password1", "password12", "password123", "passw0rd", "p@ssw0rd", "p@ssword",
            "qwertyui", "qwerty12", "qwerty123", "qwertyuiop", "asdfghjk", "asdfasdf", "zxcvbnm1",
            "iloveyou", "iloveyou1", "sunshine", "princess", "football", "baseball", "superman",
            "starwars", "trustno1", "letmein1", "welcome1", "welcome123", "admin123", "abc12345",
            "abcd1234", "1q2w3e4r", "1qaz2wsx", "qazwsxed", "monkey12", "dragon12", "master12",
            "salasana", "salasana1", "salasana123", "losenord", "losenord1", "suomi123", "finland1",
            "helsinki", "helsinki1", "opas1234", "opasopas", "kissa123", "koira123", "perkele1");

    private final boolean breachCheck;
    private final HttpClient http;
    private final String rangeApi;

    public PasswordPolicy(@Value("${opas.passwords.breach-check:true}") boolean breachCheck,
            @Value("${opas.passwords.breach-api:https://api.pwnedpasswords.com/range/}") String rangeApi) {
        this.breachCheck = breachCheck;
        this.rangeApi = rangeApi;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    }

    /** Throws {@link WeakPasswordException} when {@code password} is too easy to guess. */
    public void check(String password, @Nullable String email) {
        if (password == null || isGuessable(password, email) || (breachCheck && isBreached(password))) {
            throw new WeakPasswordException();
        }
    }

    static boolean isGuessable(String password, @Nullable String email) {
        String lower = password.toLowerCase(Locale.ROOT);
        if (COMMON.contains(lower)) {
            return true;
        }
        // One character repeated, or a straight run like 23456789 / abcdefgh.
        if (lower.chars().distinct().count() <= 2 || isSequence(lower)) {
            return true;
        }
        if (email != null) {
            String local = email.toLowerCase(Locale.ROOT).split("@", 2)[0];
            if (local.length() >= 4 && lower.contains(local)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSequence(String s) {
        int up = 0;
        int down = 0;
        for (int i = 1; i < s.length(); i++) {
            int d = s.charAt(i) - s.charAt(i - 1);
            if (d == 1) up++;
            if (d == -1) down++;
        }
        return up == s.length() - 1 || down == s.length() - 1;
    }

    boolean isBreached(String password) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1").digest(password.getBytes(StandardCharsets.UTF_8));
            String hash = HexFormat.of().withUpperCase().formatHex(digest);
            String prefix = hash.substring(0, 5);
            String suffix = hash.substring(5);
            HttpRequest request = HttpRequest.newBuilder(URI.create(rangeApi + prefix))
                    .timeout(Duration.ofSeconds(3))
                    // Padding hides from observers how many matches this prefix really has.
                    .header("Add-Padding", "true")
                    .header("User-Agent", "Opas-backend")
                    .GET().build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Breached-password check unavailable (HTTP {}); skipped", response.statusCode());
                return false;
            }
            for (String line : response.body().split("\r?\n")) {
                int colon = line.indexOf(':');
                if (colon > 0 && line.substring(0, colon).equalsIgnoreCase(suffix)
                        && !line.substring(colon + 1).trim().equals("0")) {
                    return true;
                }
            }
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            log.warn("Breached-password check failed; skipped: {}", e.toString());
            return false;
        }
    }
}
