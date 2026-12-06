
package mcp_agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("!server & !file")
@RestController
@RequestMapping("/math")
public class MathAgentController {

    private final ChatClient mathClient;

    public MathAgentController(
            ChatClient.Builder chatClientBuilder,
            SyncMcpToolCallbackProvider toolCallbackProvider) {

        this.mathClient = chatClientBuilder
                .defaultSystem("""
                        You are the Math Agent in a multi-agent AI system.

                        Your responsibilities:
                        1. Solve mathematical problems.
                        2. Use available calculator MCP tools for arithmetic calculations.
                        3. Break complex calculations into steps.
                        4. Explain mathematical reasoning clearly.
                        5. Never invent calculator tool results.
                        6. Handle division by zero safely.

                        Available MCP tools:
                        - add
                        - subtract
                        - multiply
                        - divide
                        - power
                        - squareRoot
                        - modulo
                        - percentage

                        Always use the calculator tools for arithmetic instead of mental calculation.
                        """)
                .defaultToolCallbacks(toolCallbackProvider)
                .build();
    }

    @PostMapping("/ask")
    public String calculate(@RequestBody MathRequest request) {
        return mathClient.prompt()
                .user(request.message())
                .call()
                .content();
    }

    public record MathRequest(String message) {
    }
}
