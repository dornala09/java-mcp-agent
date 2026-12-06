
package mcp_agent;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("!server & !file")
@RestController
@RequestMapping("/admin")
public class AdminController {

    @GetMapping("/status")
    public String adminStatus() {
        return "Admin access granted!";
    }
}

