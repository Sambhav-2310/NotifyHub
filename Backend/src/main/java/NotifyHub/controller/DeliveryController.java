package NotifyHub.controller;

import NotifyHub.security.ApiKeyPrincipal;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/delivery")
public class DeliveryController {

    @GetMapping("/auth-check")
    public Map<String, Object> checkAuthentication(
            @AuthenticationPrincipal ApiKeyPrincipal principal) {

        return Map.of(
                "message", "API key authentication successful",
                "applicationId", principal.applicationId(),
                "apiKeyId", principal.apiKeyId()
        );
    }
}