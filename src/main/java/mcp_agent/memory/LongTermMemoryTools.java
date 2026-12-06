
package mcp_agent.memory;

import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

@Component
@Profile("!server & !file")
public class LongTermMemoryTools {

    private final LongTermMemoryService memoryService;

    public LongTermMemoryTools(LongTermMemoryService memoryService) {
        this.memoryService = memoryService;
    }

    @Tool(description = """
            Save a new long-term memory for a user.
            Use this when the user explicitly asks to remember or save
            information, or shares a new durable fact.
            Do not overwrite existing memories.
            """)
    public String saveLongTermMemory(
            @ToolParam(description = "User identifier") String userId,
            @ToolParam(description = "Memory category") String category,
            @ToolParam(description = "Information to remember") String memory) {

        return memoryService.saveMemory(userId, category, memory);
    }

    @Tool(description = "Retrieve all long-term memories for a user.")
    public String getLongTermMemories(
            @ToolParam(description = "User identifier") String userId) {

        List<String> memories = memoryService.getMemories(userId);
        return String.join("\n", memories);
    }

    @Tool(description = "Retrieve memories from a specific category.")
    public String getMemoriesByCategory(
            @ToolParam(description = "User identifier") String userId,
            @ToolParam(description = "Memory category") String category) {

        List<String> memories =
                memoryService.getMemoriesByCategory(userId, category);

        return String.join("\n", memories);
    }

    @Tool(description = "Search long-term memories.")
    public String searchLongTermMemories(
            @ToolParam(description = "User identifier") String userId,
            @ToolParam(description = "Search keyword") String keyword) {

        List<String> memories =
                memoryService.searchMemories(userId, keyword);

        return String.join("\n", memories);
    }

    // Intentionally not exposed as an AI tool.
    // Prevents automatic overwriting of existing memories.
    public String updateLongTermMemory(
            String userId,
            String oldMemory,
            String newMemory) {

        return memoryService.updateMemory(
                userId, oldMemory, newMemory);
    }

    @Tool(description = "Delete a specific long-term memory when explicitly requested.")
    public String deleteLongTermMemory(
            @ToolParam(description = "User identifier") String userId,
            @ToolParam(description = "Memory to delete") String memory) {

        memoryService.deleteMemory(userId, memory);
        return "Memory deletion requested.";
    }
}
