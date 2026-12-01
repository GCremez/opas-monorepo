package com.opas.service;

import com.opas.config.AiConsentRequiredException;
import com.opas.domain.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Letter text only goes to the AI for people who agreed to the current consent screen
 * (GDPR Art. 9(2)(a)). The app asks first, but the server is the one that has to
 * enforce it: a withdrawn consent, an old app or a script must not reach Claude.
 */
@Component
public class AiConsentGuard {

    private final String currentVersion;

    public AiConsentGuard(@Value("${opas.ai.consent-version:v4}") String currentVersion) {
        this.currentVersion = currentVersion;
    }

    public boolean hasConsent(User user) {
        return user != null && currentVersion.equals(user.getAiConsentVersion());
    }

    public void require(User user) {
        if (!hasConsent(user)) {
            throw new AiConsentRequiredException();
        }
    }
}
