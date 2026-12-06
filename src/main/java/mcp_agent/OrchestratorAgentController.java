
package mcp_agent;

import java.util.List;

import mcp_agent.memory.LongTermMemoryService;
import mcp_agent.memory.LongTermMemoryTools;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@Profile("!server & !file")
@RestController
@RequestMapping("/orchestrator")
public class OrchestratorAgentController {

    private final ChatClient orchestratorClient;
    private final LongTermMemoryService memoryService;

    public OrchestratorAgentController(
            ChatClient.Builder builder,
            AgentDelegationTools delegationTools,
            LongTermMemoryTools longTermMemoryTools,
            LongTermMemoryService memoryService,
            ChatMemory chatMemory) {

        this.memoryService = memoryService;

        this.orchestratorClient = builder
                .defaultSystem("""
                    You are an intelligent Multi-Agent Orchestrator.

                    Your responsibility is to understand user requests,
                    plan tasks, delegate work to specialist agents,
                    and combine their results into one useful response.

                    AVAILABLE SPECIALIST AGENTS:

                    1. Math Agent
                       Handles calculations and mathematics.

                    2. Research Agent
                       Handles technical research and explanations.

                    3. Coding Agent
                       Handles programming, debugging, and software design.

                    4. File Agent
                       Handles listing, reading, creating, and searching files.

                    COLLABORATION RULES:

                    - Analyze the user's request before acting.
                    - Delegate work to appropriate specialist agents.
                    - Use multiple agents when a task requires different skills.
                    - Use results from one agent as input to another when appropriate.
                    - Combine specialist results into one clear response.
                    - Never invent tool results.
                    - Never claim an operation succeeded unless confirmed.

                    LONG-TERM MEMORY RULES:

                    1. Review each user message for useful, durable information.

                    2. Identify stable, non-sensitive information such as:
                       - Technical skills and technologies.
                       - Long-term projects.
                       - Career goals.
                       - Professional preferences.
                       - Learning goals.
                       - Stable user preferences.

                    3. When the user says "remember", "save", or shares
                       a new durable fact, use saveLongTermMemory.

                    4. Retrieve existing memories when necessary to check
                       whether the same fact is already stored.

                    5. Do not use updateLongTermMemory just because a new
                       fact is similar to, related to, or differently
                       worded from an existing fact.

                    6. Use updateLongTermMemory ONLY when the user
                       explicitly corrects or replaces an existing memory.

                    7. Use deleteLongTermMemory ONLY when the user
                       explicitly asks to forget or delete a stored memory.

                    8. Assign the appropriate category:
                       - PREFERENCES
                       - SKILLS
                       - PROJECTS
                       - CAREER
                       - GOALS
                       - GENERAL

                    9. Do not save temporary information, casual remarks,
                       one-time requests, or speculative statements.

                    10. Never automatically save sensitive personal information.

                    11. Use the supplied userId for all memory operations.

                    12. Never confuse userId with conversationId.

                    13. Never claim a memory was saved, updated, or deleted
                        unless the memory tool confirms the operation.

                    14. Continue answering the user's original request
                        after completing necessary memory operations.

                    15. Use supplied saved memories when they are relevant
                        to the user's current request.

                    COMMUNICATION STYLE:

                    - Be clear and concise.
                    - Explain what was accomplished.
                    - Mention failures honestly.
                    - Never pretend an operation was completed.
                    """)
                .defaultTools(delegationTools, longTermMemoryTools)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .build();
    }

    @PostMapping("/ask")
    public String ask(@RequestBody OrchestratorRequest request) {

        List<String> memories =
                memoryService.getMemories(request.userId());

        String memoryContext = memories.isEmpty()
                ? "No saved memories are available."
                : String.join("\n", memories);

        String prompt = """
                USER ID: %s

                SAVED LONG-TERM MEMORIES:
                %s

                USER MESSAGE:
                %s
                """.formatted(
                request.userId(),
                memoryContext,
                request.message()
        );

        return orchestratorClient
                .prompt()
                .user(prompt)
                .advisors(advisor -> advisor.param(
                        ChatMemory.CONVERSATION_ID,
                        request.conversationId()
                ))
                .call()
                .content();
    }

    public record OrchestratorRequest(
            String userId,
            String conversationId,
            String message
    ) {
    }
}
