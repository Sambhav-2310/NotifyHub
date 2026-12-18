package NotifyHub.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SendNotificationRequest {

    @NotBlank(message = "Recipient is required")
    @Email(message = "Invalid recipient email address")
    @Size(max = 255)
    private String recipient;

    @Positive(message = "Invalid template ID")
    private Long templateId;

    @Size(max = 255, message = "Subject is too long")
    private String subject;

    @Size(max = 10000, message = "Message is too long")
    private String message;

    @Size(max = 50, message = "Too many template variables")
    private Map<
            @NotBlank @Size(max = 100) String,
            @NotNull @Size(max = 2000) String
            > variables;
}