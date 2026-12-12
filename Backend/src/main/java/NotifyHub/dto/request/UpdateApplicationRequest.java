package NotifyHub.dto.request;

import NotifyHub.enums.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateApplicationRequest {

    @NotBlank(message = "Application name is required")
    @Size(max = 100, message = "Application name is too long")
    private String name;

    @Size(max = 1000, message = "Description is too long")
    private String description;

    @NotNull(message = "Application status is required")
    private ApplicationStatus status;
}