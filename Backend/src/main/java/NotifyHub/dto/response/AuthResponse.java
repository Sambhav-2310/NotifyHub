package NotifyHub.dto.response;

import lombok.*;

@Getter
@Builder
@AllArgsConstructor
public class AuthResponse {

    private String message;

    private String token;

    @Builder.Default
    private String tokenType = "Bearer";

    private UserResponse user;
}