package NotifyHub.dto.response;

import lombok.*;

@Getter
@Builder
@AllArgsConstructor
public class AuthResponse {

    private String message;

    private UserResponse user;
}