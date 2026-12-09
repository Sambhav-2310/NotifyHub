package NotifyHub.repository;

import NotifyHub.entity.ApiKey;
import NotifyHub.enums.ApiKeyStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiKeyRepository
        extends JpaRepository<ApiKey, Long> {

    Optional<ApiKey> findByKeyHash(String keyHash);

    List<ApiKey> findByApplication_Id(Long applicationId);

    Optional<ApiKey> findByIdAndApplication_Id(
            Long id, Long applicationId);

    Optional<ApiKey> findByKeyHashAndStatus(
            String keyHash, ApiKeyStatus status);
}