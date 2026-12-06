
package mcp_agent;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("!server & !file")
@Component
public class AgentDelegationTools {

    private final MathAgentController mathAgent;
    private final ResearchAgentController researchAgent;
    private final CodingAgentController codingAgent;
    private final FileAgentController fileAgent;

    public AgentDelegationTools(
            MathAgentController mathAgent,
            ResearchAgentController researchAgent,
            CodingAgentController codingAgent,
            FileAgentController fileAgent) {

        this.mathAgent = mathAgent;
        this.researchAgent = researchAgent;
        this.codingAgent = codingAgent;
        this.fileAgent = fileAgent;
    }

    @Tool(
            name = "delegateToMathAgent",
            description = "Delegate mathematical calculations and math problems to the Math Agent")
    public String delegateToMathAgent(
            @ToolParam(description = "The mathematical task or question") String task) {

        System.out.println("DELEGATION: Math Agent called");

        return mathAgent.calculate(
                new MathAgentController.MathRequest(task));
    }

    @Tool(
            name = "delegateToResearchAgent",
            description = "Delegate technical research, explanations, and technology comparisons to the Research Agent")
    public String delegateToResearchAgent(
            @ToolParam(description = "The research question or topic") String task) {

        System.out.println("DELEGATION: Research Agent called");

        return researchAgent.research(
                new ResearchAgentController.ResearchRequest(task));
    }

    @Tool(
            name = "delegateToCodingAgent",
            description = "Delegate programming, code generation, debugging, and software design tasks to the Coding Agent")
    public String delegateToCodingAgent(
            @ToolParam(description = "The programming task or coding question") String task) {

        System.out.println("DELEGATION: Coding Agent called");

        return codingAgent.code(
                new CodingAgentController.CodingRequest(task));
    }

    @Tool(
            name = "delegateToFileAgent",
            description = "Delegate file listing, reading, creating, and searching tasks to the File Agent")
    public String delegateToFileAgent(
            @ToolParam(description = "The file operation to perform") String task) {

        System.out.println("DELEGATION: File Agent called");

        return fileAgent.manageFiles(
                new FileAgentController.FileRequest(task));
    }
}
