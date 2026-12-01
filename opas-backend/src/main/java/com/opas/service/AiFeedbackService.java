package com.opas.service;

import com.opas.config.ResourceNotFoundException;
import com.opas.domain.Document;
import com.opas.dto.AiFeedbackRequest;
import com.opas.repository.DocumentRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Stores "Report this answer" reports for review (Play AI-Generated Content policy). */
@Service
public class AiFeedbackService {

    private static final Logger log = LoggerFactory.getLogger(AiFeedbackService.class);

    private final DocumentRepository documentRepository;
    private final JdbcTemplate jdbc;
    private final MeterRegistry registry;

    public AiFeedbackService(DocumentRepository documentRepository, JdbcTemplate jdbc, MeterRegistry registry) {
        this.documentRepository = documentRepository;
        this.jdbc = jdbc;
        this.registry = registry;
    }

    @Transactional
    public UUID report(UUID userId, UUID documentId, AiFeedbackRequest request) {
        Document document = documentRepository.findById(documentId).orElseThrow(ResourceNotFoundException::new);
        if (!document.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException();
        }
        String comment = request.comment() == null || request.comment().isBlank() ? null : request.comment().trim();
        UUID id = UUID.randomUUID();
        jdbc.update("INSERT INTO ai_feedback (id, user_id, document_id, target, reason, comment) VALUES (?, ?, ?, ?, ?, ?)",
                id, userId, documentId, request.target(), request.reason(), comment);
        Counter.builder("opas.ai_feedback.reported").tag("target", request.target()).tag("reason", request.reason())
                .description("AI answers reported by users").register(registry).increment();
        // WARN so it shows up in the log alerts; ids only, never the comment or letter text.
        log.warn("AI answer reported: feedbackId={}, documentId={}, target={}, reason={}", id, documentId,
                request.target(), request.reason());
        return id;
    }
}
