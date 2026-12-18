package NotifyHub.controller;

import NotifyHub.dto.response.NotificationResponse;
import NotifyHub.dto.response.NotificationPageResponse;
import NotifyHub.dto.response.NotificationStatsResponse;
import NotifyHub.enums.NotificationStatus;
import NotifyHub.service.NotificationHistoryService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/applications/{applicationId}/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationHistoryService historyService;

    // 1. Get notification history
    @GetMapping
    public ResponseEntity<NotificationPageResponse> getNotifications(
            Authentication authentication,

            @PathVariable("applicationId")
            Long applicationId,

            @RequestParam(name = "status", required = false)
            NotificationStatus status,

            @RequestParam(name = "page", defaultValue = "0")
            int page,

            @RequestParam(name = "size", defaultValue = "10")
            int size) {

        return ResponseEntity.ok(
                historyService.getNotifications(
                        authentication.getName(),
                        applicationId,
                        status,
                        page,
                        size));
    }

    // 2. Get specific notification
    @GetMapping("/{notificationId}")
    public ResponseEntity<NotificationResponse> getNotificationById(
            Authentication authentication,

            @PathVariable("applicationId")
            Long applicationId,

            @PathVariable("notificationId")
            Long notificationId) {

        return ResponseEntity.ok(
                historyService.getNotificationById(
                        authentication.getName(),
                        applicationId,
                        notificationId));
    }

    // 3. Get notification statistics
    @GetMapping("/stats")
    public ResponseEntity<NotificationStatsResponse> getNotificationStats(
            Authentication authentication,
            @PathVariable("applicationId") Long applicationId) {

        return ResponseEntity.ok(
                historyService.getNotificationStats(
                        authentication.getName(),
                        applicationId));
    }
}