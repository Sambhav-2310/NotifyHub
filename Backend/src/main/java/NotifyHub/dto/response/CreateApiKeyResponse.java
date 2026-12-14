package NotifyHub.dto.response;

import lombok.*;

@Getter
@Builder
@AllArgsConstructor
public class CreateApiKeyResponse {

    private String apiKey;

    private ApiKeyResponse keyDetails;

    private String message;
}