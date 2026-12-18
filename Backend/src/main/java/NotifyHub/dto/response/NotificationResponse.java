package NotifyHub.dto.response;

import NotifyHub.enums.NotificationChannel;
import NotifyHub.enums.NotificationStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class NotificationResponse {

    private Long id;

    private Long applicationId;

    private Long templateId;

    private String recipient;

    private NotificationChannel channel;

    private String subject;

    private String message;

    private NotificationStatus status;

    private int retryCount;

    private String errorMessage;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime sentAt;
}