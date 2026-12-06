
package mcp_agent;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RefreshTokenService {

    private final RefreshTokenRepository repository;

    public RefreshTokenService(RefreshTokenRepository repository) {
        this.repository = repository;
    }

    public RefreshToken createRefreshToken(String username) {
        String token = UUID.randomUUID().toString();

        RefreshToken refreshToken = new RefreshToken(
                username,
                token,
                Instant.now().plus(7, ChronoUnit.DAYS),
                false
        );

        return repository.save(refreshToken);
    }

    public RefreshToken verifyRefreshToken(String token) {
        RefreshToken refreshToken = repository
                .findByTokenAndRevokedFalse(token)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid refresh token"
                ));

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            refreshToken.setRevoked(true);
            repository.save(refreshToken);

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token expired"
            );
        }

        return refreshToken;
    }

    public void revokeRefreshToken(String token) {
        repository.findByToken(token).ifPresent(refreshToken -> {
            refreshToken.setRevoked(true);
            repository.save(refreshToken);
        });
    }
}

