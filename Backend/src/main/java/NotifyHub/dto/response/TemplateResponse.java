package NotifyHub.dto.response;

import NotifyHub.enums.NotificationChannel;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class TemplateResponse {

    private Long id;

    private Long applicationId;

    private String name;

    private NotificationChannel channel;

    private String subject;

    private String body;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}