package com.opas.service;

import com.opas.dto.DocumentSearchResult;
import java.util.List;
import java.util.UUID;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Stores and searches document embeddings (pgvector).
 *
 * <p>Plain JDBC with {@code CAST(? AS vector)}: Hibernate's native-query parser read
 * {@code ?1::vector} as a parameter named "1::vector" and threw "Ordinal parameter label
 * was not an integer", so no embedding was ever stored and search never matched.
 */
@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final JdbcTemplate jdbc;

    public EmbeddingService(EmbeddingModel embeddingModel, JdbcTemplate jdbc) {
        this.embeddingModel = embeddingModel;
        this.jdbc = jdbc;
    }

    /**
     * Runs in its own transaction: a failure here must never roll back the decode that
     * called it (a failed statement aborts the whole Postgres transaction it runs in).
     * Call it after the decode has committed, so the two never wait on the same row.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void storeEmbedding(UUID documentId, String text) {
        String vector = toVectorLiteral(embeddingModel.embed(text));
        jdbc.update("UPDATE documents SET embedding = CAST(? AS vector) WHERE id = ?", vector, documentId);
    }

    @Transactional(readOnly = true)
    public List<UUID> searchSimilar(UUID userId, String query, int limit) {
        String vector = toVectorLiteral(embeddingModel.embed(query));
        return jdbc.queryForList(
                "SELECT id FROM documents WHERE user_id = ? AND embedding IS NOT NULL "
                        + "ORDER BY embedding <=> CAST(? AS vector) LIMIT ?",
                UUID.class, userId, vector, limit);
    }

    @Transactional(readOnly = true)
    public List<DocumentSearchResult> searchSimilarWithScore(UUID userId, String query, int limit) {
        String vector = toVectorLiteral(embeddingModel.embed(query));
        return jdbc.query(
                "SELECT id, filename, 1 - (embedding <=> CAST(? AS vector)) AS similarity "
                        + "FROM documents WHERE user_id = ? AND embedding IS NOT NULL "
                        + "ORDER BY embedding <=> CAST(? AS vector) LIMIT ?",
                (rs, i) -> new DocumentSearchResult(rs.getObject("id", UUID.class), rs.getString("filename"),
                        rs.getDouble("similarity")),
                vector, userId, vector, limit);
    }

    /** pgvector's text form, e.g. {@code [0.1,0.2,0.3]}, which {@code CAST(? AS vector)} reads. */
    static String toVectorLiteral(float[] vector) {
        StringBuilder sb = new StringBuilder(vector.length * 10).append('[');
        for (int i = 0; i < vector.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(vector[i]);
        }
        return sb.append(']').toString();
    }
}
