package mcp_agent;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("!server & !file")
@RestController
@RequestMapping("/agent")
public class AgentController {

    private final OrchestratorAgentController orchestrator;

    public AgentController(OrchestratorAgentController orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping("/ask")
    public String ask(@Valid @RequestBody AgentRequest request) {

        return orchestrator.ask(
                new OrchestratorAgentController.OrchestratorRequest(
                        request.userId(),
                        request.conversationId(),
                        request.message()
                )
        );
    }

    public record AgentRequest(

            @NotBlank(message = "User ID is required")
            @Size(max = 100, message = "User ID cannot exceed 100 characters")
            String userId,

            @NotBlank(message = "Conversation ID is required")
            @Size(max = 100, message = "Conversation ID cannot exceed 100 characters")
            String conversationId,

            @NotBlank(message = "Message cannot be empty")
            @Size(max = 10000, message = "Message cannot exceed 10000 characters")
            String message

    ) {
    }
}