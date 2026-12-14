package NotifyHub.security;

public record ApiKeyPrincipal(
        Long apiKeyId,
        Long applicationId
) {
}