
package mcp_agent;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "APP_SECURITY_USERNAME=test-user",
        "APP_SECURITY_PASSWORD=test-password",
        "APP_ADMIN_USERNAME=test-admin",
        "APP_ADMIN_PASSWORD=test-admin-password"
})
class McpAgentApplicationTests {

    @Test
    void contextLoads() {
    }
}
