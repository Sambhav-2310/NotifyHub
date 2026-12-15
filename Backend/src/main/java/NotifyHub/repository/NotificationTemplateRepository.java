package NotifyHub.repository;

import NotifyHub.entity.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationTemplateRepository
        extends JpaRepository<NotificationTemplate, Long> {

    List<NotificationTemplate> findByApplication_Id(
            Long applicationId);

    Optional<NotificationTemplate> findByIdAndApplication_Id(
            Long id, Long applicationId);

    boolean existsByApplication_IdAndName(
            Long applicationId, String name);

    boolean existsByApplication_IdAndNameAndIdNot(
            Long applicationId, String name, Long id);
}