package NotifyHub.mapper;

import NotifyHub.dto.response.ApiKeyResponse;
import NotifyHub.entity.ApiKey;
import org.springframework.stereotype.Component;

@Component
public class ApiKeyMapper {

    public ApiKeyResponse toResponse(ApiKey apiKey) {

        return ApiKeyResponse.builder()
                .id(apiKey.getId())
                .applicationId(apiKey.getApplication().getId())
                .name(apiKey.getName())
                .keyPrefix(apiKey.getKeyPrefix())
                .status(apiKey.getStatus())
                .expiresAt(apiKey.getExpiresAt())
                .lastUsedAt(apiKey.getLastUsedAt())
                .createdAt(apiKey.getCreatedAt())
                .build();
    }
}