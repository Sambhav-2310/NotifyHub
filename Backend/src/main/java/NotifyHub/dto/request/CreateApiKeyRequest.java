package NotifyHub.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateApiKeyRequest {

    @NotBlank(message = "API key name is required")
    @Size(max = 100, message = "API key name is too long")
    private String name;

    @Future(message = "Expiration date must be in the future")
    private Instant expiresAt;
}