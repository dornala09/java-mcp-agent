
package mcp_agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@Profile("!server & !file")
@RestController
@RequestMapping("/files")
public class FileAgentController {

    private final ChatClient fileClient;

    public FileAgentController(
            ChatClient.Builder chatClientBuilder,
            SyncMcpToolCallbackProvider toolCallbackProvider) {

        this.fileClient = chatClientBuilder
                .defaultSystem("""
                        You are the File Agent in a multi-agent AI system.

                        Your responsibility is to manage files using the
                        available File MCP tools.

                        Available tools:
                        1. listFiles - List files in the workspace.
                        2. readFile - Read the contents of a file.
                        3. createFile - Create a new text file.
                        4. searchFiles - Search files for a keyword.

                        Rules:
                        - Always use the appropriate MCP tool for file operations.
                        - Never claim a file was created unless the tool confirms it.
                        - Never invent file contents.
                        - Never access files outside the approved workspace.
                        - Ask for a file name or content if required information is missing.
                        - Explain the result clearly.
                        """)
                .defaultToolCallbacks(toolCallbackProvider)
                .build();
    }

    @PostMapping("/ask")
    public String manageFiles(@RequestBody FileRequest request) {

        return fileClient.prompt()
                .user(request.message())
                .call()
                .content();
    }

    public record FileRequest(String message) {
    }
}

