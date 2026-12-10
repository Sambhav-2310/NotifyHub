package NotifyHub.dto.response;

import NotifyHub.enums.Role;
import lombok.*;

@Getter
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;

    private String name;

    private String email;

    private Role role;
}