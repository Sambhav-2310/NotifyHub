package NotifyHub.controller;

import NotifyHub.dto.request.CreateApiKeyRequest;
import NotifyHub.dto.response.ApiKeyResponse;
import NotifyHub.dto.response.CreateApiKeyResponse;
import NotifyHub.service.ApiKeyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications/{applicationId}/api-keys")
@RequiredArgsConstructor
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    // 1. Generate API key
    @PostMapping
    public ResponseEntity<CreateApiKeyResponse> createApiKey(
            Authentication authentication,
            @PathVariable("applicationId") Long applicationId,
            @Valid @RequestBody CreateApiKeyRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .header("Cache-Control", "no-store")
                .body(apiKeyService.createApiKey(
                        authentication.getName(),
                        applicationId,
                        request));
    }

    // 2. Get all API keys
    @GetMapping
    public ResponseEntity<List<ApiKeyResponse>> getAllApiKeys(
            Authentication authentication,
            @PathVariable("applicationId") Long applicationId) {

        return ResponseEntity.ok(
                apiKeyService.getAllApiKeys(
                        authentication.getName(),
                        applicationId));
    }

    // 3. Get API key by ID
    @GetMapping("/{keyId}")
    public ResponseEntity<ApiKeyResponse> getApiKeyById(
            Authentication authentication,
            @PathVariable("applicationId") Long applicationId,
            @PathVariable("keyId") Long keyId) {

        return ResponseEntity.ok(
                apiKeyService.getApiKeyById(
                        authentication.getName(),
                        applicationId,
                        keyId));
    }

    // 4. Revoke API key
    @DeleteMapping("/{keyId}")
    public ResponseEntity<Void> revokeApiKey(
            Authentication authentication,
            @PathVariable("applicationId") Long applicationId,
            @PathVariable("keyId") Long keyId) {

        apiKeyService.revokeApiKey(
                authentication.getName(),
                applicationId,
                keyId);

        return ResponseEntity.noContent().build();
    }
}