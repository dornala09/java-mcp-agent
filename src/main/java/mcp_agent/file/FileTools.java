
package mcp_agent.file;

import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

@Profile("file")
@Component
public class FileTools {

    private final Path baseDirectory =
            Path.of(System.getProperty("user.home"),
                    "mcp-file-workspace")
                    .toAbsolutePath()
                    .normalize();

    public FileTools() throws IOException {
        Files.createDirectories(baseDirectory);
    }

    private Path safePath(String fileName) throws IOException {

        Path path = baseDirectory.resolve(fileName).normalize();

        if (!path.startsWith(baseDirectory)
                || path.equals(baseDirectory)) {
            throw new IllegalArgumentException(
                    "Access outside the approved workspace is not allowed");
        }

        return path;
    }

    @McpTool(
            name = "listFiles",
            description = "List files in the approved file workspace")
    public List<String> listFiles() throws IOException {

        System.out.println("MCP TOOL CALLED: listFiles");

        try (Stream<Path> files = Files.list(baseDirectory)) {
            return files
                    .map(path -> path.getFileName().toString())
                    .toList();
        }
    }

    @McpTool(
            name = "readFile",
            description = "Read a text file from the approved workspace")
    public String readFile(
            @McpToolParam(description = "File name") String fileName)
            throws IOException {

        System.out.println("MCP TOOL CALLED: readFile(" + fileName + ")");

        Path path = safePath(fileName);

        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("File does not exist");
        }

        return Files.readString(path);
    }

    @McpTool(
            name = "createFile",
            description = "Create a new text file in the approved workspace")
    public String createFile(
            @McpToolParam(description = "File name") String fileName,
            @McpToolParam(description = "Text content") String content)
            throws IOException {

        System.out.println("MCP TOOL CALLED: createFile(" + fileName + ")");

        Path path = safePath(fileName);

        if (Files.exists(path)) {
            throw new IllegalArgumentException(
                    "File already exists. Choose another name.");
        }

        Files.writeString(path, content);

        return "File created successfully: " + fileName;
    }

    @McpTool(
            name = "searchFiles",
            description = "Search text files for a keyword in the approved workspace")
    public List<String> searchFiles(
            @McpToolParam(description = "Keyword to search for") String keyword)
            throws IOException {

        System.out.println("MCP TOOL CALLED: searchFiles(" + keyword + ")");

        try (Stream<Path> files = Files.list(baseDirectory)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(path -> {
                        try {
                            return Files.readString(path).contains(keyword);
                        } catch (IOException e) {
                            return false;
                        }
                    })
                    .map(path -> path.getFileName().toString())
                    .toList();
        }
    }
}
