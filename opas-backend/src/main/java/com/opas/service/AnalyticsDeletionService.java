package com.opas.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Deletes a person and their events from PostHog when their Opas account is deleted. The
 * app identifies people in PostHog by account UUID only, so that UUID is the distinct ID.
 *
 * <p>Needs a PostHog personal API key with the {@code person:write} scope and the project
 * ID. Without them this does nothing (local dev), and logs once per call so a missing key
 * in production is noticed.
 */
@Service
public class AnalyticsDeletionService {

    private static final Logger log = LoggerFactory.getLogger(AnalyticsDeletionService.class);

    private final String apiHost;
    private final String projectId;
    private final String personalApiKey;
    private final ObjectMapper objectMapper;
    private final HttpClient http;

    public AnalyticsDeletionService(@Value("${opas.posthog.api-host:https://eu.posthog.com}") String apiHost,
            @Value("${opas.posthog.project-id:}") String projectId,
            @Value("${opas.posthog.personal-api-key:}") String personalApiKey, ObjectMapper objectMapper) {
        this.apiHost = apiHost.endsWith("/") ? apiHost.substring(0, apiHost.length() - 1) : apiHost;
        this.projectId = projectId;
        this.personalApiKey = personalApiKey;
        this.objectMapper = objectMapper;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    public boolean isConfigured() {
        return !projectId.isBlank() && !personalApiKey.isBlank();
    }

    /** Best effort: a PostHog outage must never block an account deletion. */
    public void deletePerson(String distinctId) {
        if (!isConfigured()) {
            log.warn("PostHog deletion skipped for a deleted account: POSTHOG_PROJECT_ID / POSTHOG_PERSONAL_API_KEY not set");
            return;
        }
        try {
            String body = objectMapper.writeValueAsString(Map.of("distinct_ids", List.of(distinctId)));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiHost + "/api/projects/" + projectId
                            + "/persons/bulk_delete/?delete_events=true"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", "Bearer " + personalApiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<Void> response = http.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() >= 300) {
                log.error("PostHog person deletion failed with HTTP {} (delete it by hand in PostHog)",
                        response.statusCode());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("PostHog person deletion interrupted (delete it by hand in PostHog)");
        } catch (Exception e) {
            log.error("PostHog person deletion failed (delete it by hand in PostHog): {}", e.toString());
        }
    }
}
