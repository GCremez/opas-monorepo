package com.opas.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.opas.domain.Document;
import com.opas.domain.User;
import com.opas.dto.DocumentSearchResult;
import com.opas.service.EmbeddingService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Stores and searches embeddings against real Postgres + pgvector. Mocks can't catch this:
 * the old native query failed only when Hibernate parsed it ("Ordinal parameter label was
 * not an integer"), so no letter ever got an embedding.
 */
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(EmbeddingService.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class EmbeddingPersistenceTest {

    @Container
    @SuppressWarnings("resource")
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("pgvector/pgvector:pg16");

    @DynamicPropertySource
    static void datasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @MockBean
    private EmbeddingModel embeddingModel;

    @Autowired
    private EmbeddingService embeddingService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DocumentRepository documentRepository;
    @Autowired
    private JdbcTemplate jdbc;

    private static float[] vector(float first) {
        float[] v = new float[384];
        v[0] = first;
        v[1] = 1f;
        return v;
    }

    @Test
    void storesAndFindsAnEmbedding() {
        User user = new User();
        user.setEmail("embed-" + UUID.randomUUID() + "@example.com");
        user.setPasswordHash("x");
        user.setName("Embed");
        user.setLanguage("en");
        user = userRepository.save(user);
        Document document = new Document();
        document.setUser(user);
        document.setFilename("kela.pdf");
        document.setS3Key("k-" + UUID.randomUUID());
        document.setStatus("ready");
        document = documentRepository.save(document);

        org.mockito.Mockito.when(embeddingModel.embed(org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(vector(0.5f));

        embeddingService.storeEmbedding(document.getId(), "Kela housing allowance decision");

        assertNotNull(jdbc.queryForObject("SELECT embedding::text FROM documents WHERE id = ?", String.class,
                document.getId()));

        List<UUID> ids = embeddingService.searchSimilar(user.getId(), "housing", 5);
        assertEquals(List.of(document.getId()), ids);

        List<DocumentSearchResult> results = embeddingService.searchSimilarWithScore(user.getId(), "housing", 5);
        assertEquals(1, results.size());
        assertEquals("kela.pdf", results.get(0).filename());
        assertEquals(1.0, results.get(0).similarity(), 1e-6);
    }
}
