package NotifyHub.repository;

import NotifyHub.entity.ApiKey;
import NotifyHub.enums.ApiKeyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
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

    @Modifying
    @Query("""
        UPDATE ApiKey k
        SET k.lastUsedAt = :usedAt
        WHERE k.id = :id
        AND k.status = :status
        """)
    int updateLastUsedAt(
            @Param("id") Long id,
            @Param("usedAt") LocalDateTime usedAt,
            @Param("status") ApiKeyStatus status);
}