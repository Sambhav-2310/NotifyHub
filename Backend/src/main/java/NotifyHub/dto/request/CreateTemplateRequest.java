package NotifyHub.dto.request;

import NotifyHub.enums.NotificationChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateTemplateRequest {

    @NotBlank(message = "Template name is required")
    @Size(max = 100, message = "Template name is too long")
    private String name;

    @NotNull(message = "Notification channel is required")
    private NotificationChannel channel;

    @Size(max = 255, message = "Subject is too long")
    private String subject;

    @NotBlank(message = "Template body is required")
    @Size(max = 10000, message = "Template body is too long")
    private String body;
}