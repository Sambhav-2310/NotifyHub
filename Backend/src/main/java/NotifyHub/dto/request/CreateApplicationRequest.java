package NotifyHub.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateApplicationRequest {

    @NotBlank(message = "Application name is required")
    @Size(max = 100, message = "Application name is too long")
    private String name;

    @Size(max = 1000, message = "Description is too long")
    private String description;
}