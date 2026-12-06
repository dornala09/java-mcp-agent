
package mcp_agent;

import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("!server & !file")
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserDetailsService userDetailsService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            UserDetailsService userDetailsService) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.username(),
                                request.password()
                        )
                );

        String role = getRole(authentication.getAuthorities());

        String accessToken = jwtService.generateToken(
                authentication.getName(), role);

        RefreshToken refreshToken =
                refreshTokenService.createRefreshToken(
                        authentication.getName());

        return Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken.getToken()
        );
    }

    @PostMapping("/refresh")
    public Map<String, String> refresh(
            @RequestBody RefreshRequest request) {

        RefreshToken oldToken =
                refreshTokenService.verifyRefreshToken(
                        request.refreshToken());

        UserDetails user = userDetailsService.loadUserByUsername(
                oldToken.getUsername());

        String role = getRole(user.getAuthorities());

        refreshTokenService.revokeRefreshToken(
                oldToken.getToken());

        String newAccessToken = jwtService.generateToken(
                user.getUsername(), role);

        RefreshToken newRefreshToken =
                refreshTokenService.createRefreshToken(
                        user.getUsername());

        return Map.of(
                "accessToken", newAccessToken,
                "refreshToken", newRefreshToken.getToken()
        );
    }

    @PostMapping("/logout")
    public Map<String, String> logout(
            @RequestBody RefreshRequest request) {

        refreshTokenService.revokeRefreshToken(
                request.refreshToken());

        return Map.of("message", "Logged out successfully");
    }

    private String getRole(
            java.util.Collection<? extends GrantedAuthority> authorities) {

        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(role -> role.equals("ROLE_ADMIN"))
                .findFirst()
                .orElse("ROLE_USER")
                .replace("ROLE_", "");
    }

    public record LoginRequest(String username, String password) {}

    public record RefreshRequest(String refreshToken) {}
}
