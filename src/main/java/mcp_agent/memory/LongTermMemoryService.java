
package mcp_agent.memory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class LongTermMemoryService {

    private static final double DUPLICATE_SIMILARITY_THRESHOLD = 0.85;
    private static final double SEARCH_SIMILARITY_THRESHOLD = 0.25;
    private static final int MAX_SEARCH_RESULTS = 5;

    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingModel embeddingModel;
    private final ObjectMapper objectMapper;

    public LongTermMemoryService(
            JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel,
            ObjectMapper objectMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.embeddingModel = embeddingModel;
        this.objectMapper = objectMapper;
    }

    // Normalize category
    private String normalizeCategory(String category) {

        if (category == null || category.isBlank()) {
            return "GENERAL";
        }

        return category.trim().toUpperCase(Locale.ROOT);
    }

    // Generate embedding
    private String generateEmbedding(String text) {

        float[] vector = embeddingModel.embed(text);

        try {
            return objectMapper.writeValueAsString(vector);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Unable to serialize memory embedding.",
                    exception);
        }
    }

    // Deserialize embedding
    private float[] deserializeEmbedding(String embedding) {

        try {
            return objectMapper.readValue(
                    embedding,
                    float[].class);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Unable to read stored memory embedding.",
                    exception);
        }
    }

    // Serialize embedding
    private String serializeVector(float[] vector) {

        try {
            return objectMapper.writeValueAsString(vector);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Unable to serialize embedding.",
                    exception);
        }
    }

    // Backfill missing embeddings
    public int backfillMissingEmbeddings(String userId) {

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList("""
                        SELECT ID, MEMORY
                        FROM AGENT_LONG_TERM_MEMORY
                        WHERE USER_ID = ?
                        AND EMBEDDING IS NULL
                        """,
                        userId);

        int updatedCount = 0;

        for (Map<String, Object> row : rows) {

            Long id = ((Number) row.get("ID")).longValue();
            String memory = (String) row.get("MEMORY");

            String embedding = generateEmbedding(memory);

            jdbcTemplate.update("""
                    UPDATE AGENT_LONG_TERM_MEMORY
                    SET EMBEDDING = ?
                    WHERE ID = ?
                    AND USER_ID = ?
                    AND EMBEDDING IS NULL
                    """,
                    embedding,
                    id,
                    userId);

            updatedCount++;
        }

        return updatedCount;
    }

    // Find similar memories across ALL categories
    private String findSimilarMemory(
            String userId,
            float[] newEmbedding) {

        backfillMissingEmbeddings(userId);

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList("""
                        SELECT MEMORY, EMBEDDING
                        FROM AGENT_LONG_TERM_MEMORY
                        WHERE USER_ID = ?
                        AND EMBEDDING IS NOT NULL
                        """,
                        userId);

        for (Map<String, Object> row : rows) {

            String existingMemory = (String) row.get("MEMORY");

            float[] existingEmbedding =
                    deserializeEmbedding(
                            row.get("EMBEDDING").toString());

            double similarity = cosineSimilarity(
                    newEmbedding,
                    existingEmbedding);

            // Debugging output
            System.out.println(
                    "MEMORY: " + existingMemory +
                    " | SIMILARITY: " + similarity
            );

            if (similarity >= DUPLICATE_SIMILARITY_THRESHOLD) {

                System.out.println(
                        "DUPLICATE DETECTED: " + existingMemory
                );

                return existingMemory;
            }
        }

        return null;
    }

    // Save memory
    public String saveMemory(
            String userId,
            String category,
            String memory) {

        String normalizedCategory = normalizeCategory(category);

        if (memory == null || memory.isBlank()) {
            return "Memory cannot be empty.";
        }

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM AGENT_LONG_TERM_MEMORY
                WHERE USER_ID = ?
                AND CATEGORY = ?
                AND MEMORY = ?
                """,
                Integer.class,
                userId,
                normalizedCategory,
                memory);

        if (count != null && count > 0) {
            return "This memory already exists in this category.";
        }

        float[] newVector = embeddingModel.embed(memory);

        String similarMemory = findSimilarMemory(
                userId,
                newVector);

        if (similarMemory != null) {
            return "A similar memory already exists: "
                    + similarMemory;
        }

        String embedding = serializeVector(newVector);

        jdbcTemplate.update("""
                INSERT INTO AGENT_LONG_TERM_MEMORY
                (USER_ID, CATEGORY, MEMORY, EMBEDDING)
                VALUES (?, ?, ?, ?)
                """,
                userId,
                normalizedCategory,
                memory,
                embedding);

        return "Memory saved successfully in "
                + normalizedCategory + ".";
    }

    // Update memory
    public String updateMemory(
            String userId,
            String oldMemory,
            String newMemory) {

        if (newMemory == null || newMemory.isBlank()) {
            return "New memory cannot be empty.";
        }

        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM AGENT_LONG_TERM_MEMORY
                WHERE USER_ID = ?
                AND MEMORY = ?
                """,
                Integer.class,
                userId,
                oldMemory);

        if (count == null || count == 0) {
            return "Original memory was not found.";
        }

        String newEmbedding = generateEmbedding(newMemory);

        jdbcTemplate.update("""
                UPDATE AGENT_LONG_TERM_MEMORY
                SET MEMORY = ?, EMBEDDING = ?
                WHERE USER_ID = ?
                AND MEMORY = ?
                """,
                newMemory,
                newEmbedding,
                userId,
                oldMemory);

        return "Memory updated successfully.";
    }

    // Get all memories
    public List<String> getMemories(String userId) {

        return jdbcTemplate.queryForList("""
                SELECT MEMORY
                FROM AGENT_LONG_TERM_MEMORY
                WHERE USER_ID = ?
                ORDER BY CREATED_AT DESC
                """,
                String.class,
                userId);
    }

    // Get memories by category
    public List<String> getMemoriesByCategory(
            String userId,
            String category) {

        return jdbcTemplate.queryForList("""
                SELECT MEMORY
                FROM AGENT_LONG_TERM_MEMORY
                WHERE USER_ID = ?
                AND CATEGORY = ?
                ORDER BY CREATED_AT DESC
                """,
                String.class,
                userId,
                normalizeCategory(category));
    }

    // Search memories
    public List<String> searchMemories(
            String userId,
            String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        backfillMissingEmbeddings(userId);

        float[] queryEmbedding = embeddingModel.embed(keyword);

        List<Map<String, Object>> rows =
                jdbcTemplate.queryForList("""
                        SELECT MEMORY, EMBEDDING
                        FROM AGENT_LONG_TERM_MEMORY
                        WHERE USER_ID = ?
                        AND EMBEDDING IS NOT NULL
                        """,
                        userId);

        List<MemorySearchResult> results =
                new ArrayList<>();

        for (Map<String, Object> row : rows) {

            String memory = (String) row.get("MEMORY");

            float[] memoryEmbedding =
                    deserializeEmbedding(
                            row.get("EMBEDDING").toString());

            double similarity = cosineSimilarity(
                    queryEmbedding,
                    memoryEmbedding);

            boolean keywordMatch =
                    memory.toLowerCase(Locale.ROOT)
                            .contains(keyword.toLowerCase(Locale.ROOT));

            if (similarity >= SEARCH_SIMILARITY_THRESHOLD
                    || keywordMatch) {

                results.add(new MemorySearchResult(
                        memory,
                        similarity));
            }
        }

        return results.stream()
                .sorted(
                        Comparator.comparingDouble(
                                MemorySearchResult::similarity)
                                .reversed()
                )
                .limit(MAX_SEARCH_RESULTS)
                .map(MemorySearchResult::memory)
                .toList();
    }

    // Cosine similarity
    private double cosineSimilarity(
            float[] vectorA,
            float[] vectorB) {

        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException(
                    "Embedding dimensions do not match.");
        }

        double dotProduct = 0.0;
        double magnitudeA = 0.0;
        double magnitudeB = 0.0;

        for (int i = 0; i < vectorA.length; i++) {

            dotProduct += vectorA[i] * vectorB[i];

            magnitudeA += vectorA[i] * vectorA[i];

            magnitudeB += vectorB[i] * vectorB[i];
        }

        if (magnitudeA == 0.0 || magnitudeB == 0.0) {
            return 0.0;
        }

        return dotProduct /
                (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));
    }

    // Delete memory
    public void deleteMemory(
            String userId,
            String memory) {

        jdbcTemplate.update("""
                DELETE FROM AGENT_LONG_TERM_MEMORY
                WHERE USER_ID = ?
                AND MEMORY = ?
                """,
                userId,
                memory);
    }

    // Search result record
    private record MemorySearchResult(
            String memory,
            double similarity) {
    }
}
