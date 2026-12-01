package com.opas.config;

/** The person has not agreed to the current AI consent screen, so no letter text may go to Claude. */
public class AiConsentRequiredException extends RuntimeException {
    public AiConsentRequiredException() {
        super("AI consent required");
    }
}
