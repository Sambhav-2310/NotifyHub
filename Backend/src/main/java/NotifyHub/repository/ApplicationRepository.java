package NotifyHub.repository;

import NotifyHub.entity.Application;
import NotifyHub.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    List<Application> findByUser_Id(Long userId);

    Optional<Application> findByIdAndUser_Id(
            Long id, Long userId);

    List<Application> findByUser_IdAndStatus(
            Long userId, ApplicationStatus status);
}