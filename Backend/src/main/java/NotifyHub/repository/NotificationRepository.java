package NotifyHub.repository;

import NotifyHub.entity.Notification;
import NotifyHub.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    Page<Notification> findByApplication_Id(
            Long applicationId, Pageable pageable);

    Page<Notification> findByApplication_IdAndStatus(
            Long applicationId,
            NotificationStatus status,
            Pageable pageable);

    Optional<Notification> findByIdAndApplication_Id(
            Long id, Long applicationId);

    long countByApplication_Id(Long applicationId);

    long countByApplication_IdAndStatus(
            Long applicationId,
            NotificationStatus status);

    boolean existsByTemplate_Id(Long templateId);
}