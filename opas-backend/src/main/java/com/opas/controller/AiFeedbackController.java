package com.opas.controller;

import com.opas.config.RateLimit;
import com.opas.dto.AiFeedbackRequest;
import com.opas.service.AiFeedbackService;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** In-app "Report this answer" for AI explanations and reply drafts. */
@RestController
@RequestMapping("/api/v1/documents/{documentId}/feedback")
public class AiFeedbackController {

    private final AiFeedbackService aiFeedbackService;

    public AiFeedbackController(AiFeedbackService aiFeedbackService) {
        this.aiFeedbackService = aiFeedbackService;
    }

    @RateLimit(key = "ai-feedback", limit = 30, windowSeconds = 3600)
    @PostMapping
    public ResponseEntity<Map<String, UUID>> report(Authentication authentication, @PathVariable UUID documentId,
            @Valid @RequestBody AiFeedbackRequest request) {
        String name = authentication.getName();
        if (name == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        UUID id = aiFeedbackService.report(UUID.fromString(name), documentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }
}
