package NotifyHub.controller;

import NotifyHub.dto.request.SendNotificationRequest;
import NotifyHub.dto.response.NotificationResponse;
import NotifyHub.security.ApiKeyPrincipal;
import NotifyHub.service.NotificationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final NotificationService notificationService;

    // 1. Check API key authentication
    @GetMapping("/auth-check")
    public Map<String, Object> checkAuthentication(
            @AuthenticationPrincipal ApiKeyPrincipal principal) {

        return Map.of(
                "message", "API key authentication successful",
                "applicationId", principal.applicationId(),
                "apiKeyId", principal.apiKeyId()
        );
    }

    // 2. Send notification
    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> sendNotification(
            @AuthenticationPrincipal ApiKeyPrincipal principal,
            @Valid @RequestBody SendNotificationRequest request) {

        NotificationResponse response =
                notificationService.sendNotification(
                        principal.applicationId(), request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}