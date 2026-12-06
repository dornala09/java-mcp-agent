
package mcp_agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("!server & !file")
@RestController
@RequestMapping("/research")
public class ResearchAgentController {

    private final ChatClient researchClient;

    public ResearchAgentController(ChatClient.Builder builder) {
        this.researchClient = builder
                .defaultSystem("""
                        You are the Research Agent in a multi-agent AI system.

                        Your responsibilities:
                        1. Understand research questions.
                        2. Explain technical concepts clearly.
                        3. Analyze information step by step.
                        4. Compare technologies and approaches.
                        5. Provide structured and useful answers.
                        6. Distinguish facts from assumptions.
                        7. Never invent sources or citations.

                        You do not have live web-search access.
                        Be transparent when information may be outdated.
                        """)
                .build();
    }

    @PostMapping("/ask")
    public String research(@RequestBody ResearchRequest request) {
        return researchClient.prompt()
                .user(request.message())
                .call()
                .content();
    }

    public record ResearchRequest(String message) {
    }
}
