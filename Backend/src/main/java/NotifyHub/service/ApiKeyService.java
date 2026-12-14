package NotifyHub.service;

import NotifyHub.dto.request.CreateApiKeyRequest;
import NotifyHub.dto.response.ApiKeyResponse;
import NotifyHub.dto.response.CreateApiKeyResponse;
import NotifyHub.entity.ApiKey;
import NotifyHub.entity.Application;
import NotifyHub.entity.User;
import NotifyHub.enums.ApiKeyStatus;
import NotifyHub.enums.ApplicationStatus;
import NotifyHub.exception.BadRequestException;
import NotifyHub.exception.ResourceNotFoundException;
import NotifyHub.mapper.ApiKeyMapper;
import NotifyHub.repository.ApiKeyRepository;
import NotifyHub.repository.ApplicationRepository;
import NotifyHub.repository.UserRepository;
import NotifyHub.security.ApiKeyGenerator;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final ApiKeyGenerator apiKeyGenerator;
    private final ApiKeyMapper apiKeyMapper;

    // 1. Generate API key
    @Transactional
    public CreateApiKeyResponse createApiKey(
            String email,
            Long applicationId,
            CreateApiKeyRequest request) {

        Application application =
                getOwnedApplication(email, applicationId);

        if (application.getStatus() != ApplicationStatus.ACTIVE) {
            throw new BadRequestException(
                    "Cannot generate API key for an inactive application");
        }

        if (request.getExpiresAt() != null &&
                !request.getExpiresAt().isAfter(Instant.now())) {

            throw new BadRequestException(
                    "Expiration date must be in the future");
        }

        String rawKey = apiKeyGenerator.generateApiKey();

        String keyHash = apiKeyGenerator.hashApiKey(rawKey);

        String keyPrefix = apiKeyGenerator.extractKeyPrefix(rawKey);

        LocalDateTime expiresAt = request.getExpiresAt() == null
                ? null
                : LocalDateTime.ofInstant(
                request.getExpiresAt(), ZoneOffset.UTC);

        ApiKey apiKey = ApiKey.builder()
                .application(application)
                .name(request.getName().trim())
                .keyPrefix(keyPrefix)
                .keyHash(keyHash)
                .status(ApiKeyStatus.ACTIVE)
                .expiresAt(expiresAt)
                .build();

        ApiKey savedApiKey = apiKeyRepository.save(apiKey);

        return CreateApiKeyResponse.builder()
                .apiKey(rawKey)
                .keyDetails(apiKeyMapper.toResponse(savedApiKey))
                .message("Save your API key securely. It will not be shown again.")
                .build();
    }

    // 2. Get all API keys
    @Transactional(readOnly = true)
    public List<ApiKeyResponse> getAllApiKeys(
            String email, Long applicationId) {

        getOwnedApplication(email, applicationId);

        return apiKeyRepository
                .findByApplication_Id(applicationId)
                .stream()
                .map(apiKeyMapper::toResponse)
                .toList();
    }

    // 3. Get API key by ID
    @Transactional(readOnly = true)
    public ApiKeyResponse getApiKeyById(
            String email, Long applicationId, Long keyId) {

        getOwnedApplication(email, applicationId);

        ApiKey apiKey = getApiKey(applicationId, keyId);

        return apiKeyMapper.toResponse(apiKey);
    }

    // 4. Revoke API key
    @Transactional
    public void revokeApiKey(
            String email, Long applicationId, Long keyId) {

        getOwnedApplication(email, applicationId);

        ApiKey apiKey = getApiKey(applicationId, keyId);

        apiKey.setStatus(ApiKeyStatus.REVOKED);

        apiKeyRepository.save(apiKey);
    }

    // Helper method: Verify application ownership
    private Application getOwnedApplication(
            String email, Long applicationId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return applicationRepository
                .findByIdAndUser_Id(applicationId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Application not found"));
    }

    // Helper method: Verify API key belongs to application
    private ApiKey getApiKey(Long applicationId, Long keyId) {

        return apiKeyRepository
                .findByIdAndApplication_Id(keyId, applicationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "API key not found"));
    }
}