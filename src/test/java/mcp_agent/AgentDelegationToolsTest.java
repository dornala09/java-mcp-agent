
package mcp_agent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AgentDelegationToolsTest {

    @Test
    void shouldDelegateToMathAgent() {
        MathAgentController math = mock(MathAgentController.class);
        ResearchAgentController research = mock(ResearchAgentController.class);
        CodingAgentController coding = mock(CodingAgentController.class);
        FileAgentController file = mock(FileAgentController.class);

        when(math.calculate(any())).thenReturn("Math result");

        AgentDelegationTools tools =
                new AgentDelegationTools(math, research, coding, file);

        String result = tools.delegateToMathAgent("Calculate 10 + 20");

        assertEquals("Math result", result);
        verify(math, times(1)).calculate(any());
    }

    @Test
    void shouldDelegateToResearchAgent() {
        MathAgentController math = mock(MathAgentController.class);
        ResearchAgentController research = mock(ResearchAgentController.class);
        CodingAgentController coding = mock(CodingAgentController.class);
        FileAgentController file = mock(FileAgentController.class);

        when(research.research(any())).thenReturn("Research result");

        AgentDelegationTools tools =
                new AgentDelegationTools(math, research, coding, file);

        String result = tools.delegateToResearchAgent("Explain Kafka");

        assertEquals("Research result", result);
        verify(research, times(1)).research(any());
    }

    @Test
    void shouldDelegateToCodingAgent() {
        MathAgentController math = mock(MathAgentController.class);
        ResearchAgentController research = mock(ResearchAgentController.class);
        CodingAgentController coding = mock(CodingAgentController.class);
        FileAgentController file = mock(FileAgentController.class);

        when(coding.code(any())).thenReturn("Coding result");

        AgentDelegationTools tools =
                new AgentDelegationTools(math, research, coding, file);

        String result = tools.delegateToCodingAgent("Write Java code");

        assertEquals("Coding result", result);
        verify(coding, times(1)).code(any());
    }

    @Test
    void shouldDelegateToFileAgent() {
        MathAgentController math = mock(MathAgentController.class);
        ResearchAgentController research = mock(ResearchAgentController.class);
        CodingAgentController coding = mock(CodingAgentController.class);
        FileAgentController file = mock(FileAgentController.class);

        when(file.manageFiles(any())).thenReturn("File result");

        AgentDelegationTools tools =
                new AgentDelegationTools(math, research, coding, file);

        String result = tools.delegateToFileAgent("List files");

        assertEquals("File result", result);
        verify(file, times(1)).manageFiles(any());
    }
}
