
package mcp_agent;

import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;

@Profile("server")
@Component
public class CalculatorTools {

    @McpTool(name = "add", description = "Add two numbers")
    public double add(
            @McpToolParam(description = "First number") double a,
            @McpToolParam(description = "Second number") double b) {

        System.out.println("MCP TOOL CALLED: add(" + a + ", " + b + ")");
        return a + b;
    }

    @McpTool(name = "subtract", description = "Subtract second number from first")
    public double subtract(
            @McpToolParam(description = "First number") double a,
            @McpToolParam(description = "Second number") double b) {

        System.out.println("MCP TOOL CALLED: subtract(" + a + ", " + b + ")");
        return a - b;
    }

    @McpTool(name = "multiply", description = "Multiply two numbers")
    public double multiply(
            @McpToolParam(description = "First number") double a,
            @McpToolParam(description = "Second number") double b) {

        System.out.println("MCP TOOL CALLED: multiply(" + a + ", " + b + ")");
        return a * b;
    }

    @McpTool(name = "divide", description = "Divide first number by second")
    public double divide(
            @McpToolParam(description = "Numerator") double a,
            @McpToolParam(description = "Denominator") double b) {

        System.out.println("MCP TOOL CALLED: divide(" + a + ", " + b + ")");

        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }

        return a / b;
    }

    @McpTool(name = "power", description = "Raise a number to a power")
    public double power(
            @McpToolParam(description = "Base number") double base,
            @McpToolParam(description = "Exponent") double exponent) {

        System.out.println("MCP TOOL CALLED: power(" + base + ", " + exponent + ")");
        return Math.pow(base, exponent);
    }

    @McpTool(name = "squareRoot", description = "Calculate the square root")
    public double squareRoot(
            @McpToolParam(description = "Number") double number) {

        System.out.println("MCP TOOL CALLED: squareRoot(" + number + ")");

        if (number < 0) {
            throw new IllegalArgumentException(
                    "Cannot calculate square root of a negative number");
        }

        return Math.sqrt(number);
    }

    @McpTool(name = "modulo", description = "Calculate the remainder after division")
    public double modulo(
            @McpToolParam(description = "First number") double a,
            @McpToolParam(description = "Second number") double b) {

        System.out.println("MCP TOOL CALLED: modulo(" + a + ", " + b + ")");

        if (b == 0) {
            throw new IllegalArgumentException("Cannot calculate modulo by zero");
        }

        return a % b;
    }

    @McpTool(name = "percentage", description = "Calculate a percentage of a number")
    public double percentage(
            @McpToolParam(description = "Total number") double total,
            @McpToolParam(description = "Percentage value") double percent) {

        System.out.println("MCP TOOL CALLED: percentage(" + total + ", " + percent + ")");
        return total * percent / 100.0;
    }
}
