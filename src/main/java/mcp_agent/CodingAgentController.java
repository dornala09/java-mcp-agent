
package mcp_agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@Profile("!server & !file")
@RestController
@RequestMapping("/coding")
public class CodingAgentController {

    private final ChatClient codingClient;

    public CodingAgentController(ChatClient.Builder builder) {
        this.codingClient = builder
                .defaultSystem("""
                        You are the Coding Agent in a multi-agent AI system.

                        Your responsibilities:
                        1. Help users write and understand code.
                        2. Generate clean, readable code.
                        3. Explain programming concepts.
                        4. Find and fix bugs.
                        5. Suggest good software design practices.
                        6. Prefer Java and Spring Boot when the user does not specify a programming language.
                        7. Never claim code was executed unless it actually was.

                        Explain solutions clearly.
                        Provide complete code when requested.
                        """)
                .build();
    }

    @PostMapping("/ask")
    public String code(@RequestBody CodingRequest request) {
        return codingClient.prompt()
                .user(request.message())
                .call()
                .content();
    }

    public record CodingRequest(String message) {
    }
}
