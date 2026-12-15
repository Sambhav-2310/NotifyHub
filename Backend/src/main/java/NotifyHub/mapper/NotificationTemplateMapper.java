package NotifyHub.mapper;

import NotifyHub.dto.response.TemplateResponse;
import NotifyHub.entity.NotificationTemplate;
import org.springframework.stereotype.Component;

@Component
public class NotificationTemplateMapper {

    public TemplateResponse toResponse(NotificationTemplate template) {

        return TemplateResponse.builder()
                .id(template.getId())
                .applicationId(template.getApplication().getId())
                .name(template.getName())
                .channel(template.getChannel())
                .subject(template.getSubject())
                .body(template.getBody())
                .createdAt(template.getCreatedAt())
                .updatedAt(template.getUpdatedAt())
                .build();
    }
}