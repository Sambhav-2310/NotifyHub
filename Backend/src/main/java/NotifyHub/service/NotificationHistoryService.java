package NotifyHub.service;

import NotifyHub.dto.response.NotificationResponse;
import NotifyHub.dto.response.NotificationPageResponse;
import NotifyHub.dto.response.NotificationStatsResponse;
import NotifyHub.entity.Notification;
import NotifyHub.entity.User;
import NotifyHub.enums.NotificationStatus;
import NotifyHub.exception.BadRequestException;
import NotifyHub.exception.ResourceNotFoundException;
import NotifyHub.mapper.NotificationMapper;
import NotifyHub.repository.ApplicationRepository;
import NotifyHub.repository.NotificationRepository;
import NotifyHub.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationHistoryService {

    private final NotificationRepository notificationRepository;
    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final NotificationMapper notificationMapper;

    // 1. Retrieve notification history
    @Transactional(readOnly = true)
    public NotificationPageResponse getNotifications(
            String email,
            Long applicationId,
            NotificationStatus status,
            int page,
            int size) {

        verifyOwnership(email, applicationId);

        if (page < 0) {
            throw new BadRequestException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new BadRequestException(
                    "Page size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );

        Page<Notification> notifications;

        if (status == null) {

            notifications = notificationRepository
                    .findByApplication_Id(
                            applicationId, pageable);

        } else {

            notifications = notificationRepository
                    .findByApplication_IdAndStatus(
                            applicationId, status, pageable);
        }

        Page<NotificationResponse> response =
                notifications.map(
                        notificationMapper::toResponse);

        return new NotificationPageResponse(
                response.getContent(),
                response.getNumber(),
                response.getSize(),
                response.getTotalElements(),
                response.getTotalPages(),
                response.isFirst(),
                response.isLast()
        );
    }

    // 2. Retrieve notification by ID
    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(
            String email,
            Long applicationId,
            Long notificationId) {

        verifyOwnership(email, applicationId);

        Notification notification = notificationRepository
                .findByIdAndApplication_Id(
                        notificationId, applicationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found"));

        return notificationMapper.toResponse(notification);
    }

    // 3. Verify application ownership
    private void verifyOwnership(
            String email, Long applicationId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));

        applicationRepository
                .findByIdAndUser_Id(
                        applicationId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Application not found"));
    }

    // 4. Retrieve notification statistics
    @Transactional(readOnly = true)
    public NotificationStatsResponse getNotificationStats(
            String email, Long applicationId) {

        verifyOwnership(email, applicationId);

        long total = notificationRepository
                .countByApplication_Id(applicationId);

        long pending = notificationRepository
                .countByApplication_IdAndStatus(
                        applicationId, NotificationStatus.PENDING);

        long processing = notificationRepository
                .countByApplication_IdAndStatus(
                        applicationId, NotificationStatus.PROCESSING);

        long sent = notificationRepository
                .countByApplication_IdAndStatus(
                        applicationId, NotificationStatus.SENT);

        long failed = notificationRepository
                .countByApplication_IdAndStatus(
                        applicationId, NotificationStatus.FAILED);

        double successRate = total == 0
                ? 0.0
                : (sent * 100.0) / total;

        return NotificationStatsResponse.builder()
                .applicationId(applicationId)
                .totalNotifications(total)
                .pendingNotifications(pending)
                .processingNotifications(processing)
                .sentNotifications(sent)
                .failedNotifications(failed)
                .successRate(successRate)
                .build();
    }
}