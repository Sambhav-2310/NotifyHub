package NotifyHub.service;

import NotifyHub.entity.ApiKey;
import NotifyHub.enums.ApiKeyStatus;
import NotifyHub.enums.ApplicationStatus;
import NotifyHub.repository.ApiKeyRepository;
import NotifyHub.security.ApiKeyGenerator;
import NotifyHub.security.ApiKeyPrincipal;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApiKeyAuthenticationService {

    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyGenerator apiKeyGenerator;

    @Transactional
    public Optional<ApiKeyPrincipal> authenticate(String rawKey) {

        // 1. Validate API key format
        if (rawKey == null ||
                !rawKey.matches("nh_[A-Za-z0-9_-]{43}")) {

            return Optional.empty();
        }

        // 2. Generate SHA-256 hash
        String keyHash = apiKeyGenerator.hashApiKey(rawKey);

        // 3. Find active API key
        ApiKey apiKey = apiKeyRepository
                .findByKeyHashAndStatus(
                        keyHash, ApiKeyStatus.ACTIVE)
                .orElse(null);

        if (apiKey == null) {
            return Optional.empty();
        }

        LocalDateTime now =
                LocalDateTime.now(ZoneOffset.UTC);

        // 4. Check expiration
        if (apiKey.getExpiresAt() != null &&
                !apiKey.getExpiresAt().isAfter(now)) {

            return Optional.empty();
        }

        // 5. Check application status
        if (apiKey.getApplication().getStatus()
                != ApplicationStatus.ACTIVE) {

            return Optional.empty();
        }

        // 6. Update last used timestamp
        int updated = apiKeyRepository.updateLastUsedAt(
                apiKey.getId(),
                now,
                ApiKeyStatus.ACTIVE);

        if (updated == 0) {
            return Optional.empty();
        }

        // 7. Return authenticated application identity
        return Optional.of(new ApiKeyPrincipal(
                apiKey.getId(),
                apiKey.getApplication().getId()
        ));
    }
}