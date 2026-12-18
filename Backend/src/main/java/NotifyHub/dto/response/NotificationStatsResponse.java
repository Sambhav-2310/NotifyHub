package NotifyHub.dto.response;

import lombok.*;

@Getter
@Builder
@AllArgsConstructor
public class NotificationStatsResponse {

    private Long applicationId;

    private long totalNotifications;

    private long pendingNotifications;

    private long processingNotifications;

    private long sentNotifications;

    private long failedNotifications;

    private double successRate;
}