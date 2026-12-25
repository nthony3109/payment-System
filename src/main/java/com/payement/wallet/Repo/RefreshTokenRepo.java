package com.payement.wallet.Repo;


import com.payement.wallet.Entity.RefreshToken;
import com.payement.wallet.Entity.UserEntity;
import com.payement.wallet.Enum.Status;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepo extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    List<RefreshToken> findAllByUser(UserEntity user);
    void deleteAllByUser(UserEntity user);

    @Modifying
    @Transactional
    @Query("""
            DELETE FROM RefreshToken t WHERE t.status =:status AND t.revokedAt < :cutoff
""")
    void deleteOldRevokedTokenHash(
            @Param("status") Status status,
            @Param("cutoff")LocalDateTime cutoff
            );

    @Modifying
    @Query("""
        DELETE FROM RefeshToken t WHERE t.expiredAt < :now
""")
    void deleteExpiredTokenHash(
            @Param("now") LocalDateTime now
    );

}
