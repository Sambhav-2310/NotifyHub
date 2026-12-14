package NotifyHub.dto.response;

import NotifyHub.enums.ApiKeyStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class ApiKeyResponse {

    private Long id;

    private Long applicationId;

    private String name;

    private String keyPrefix;

    private ApiKeyStatus status;

    private LocalDateTime expiresAt;

    private LocalDateTime lastUsedAt;

    private LocalDateTime createdAt;
}