package com.payement.wallet.Repo;


import com.payement.wallet.Entity.RefreshToken;
import com.payement.wallet.Entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepo extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);
    List<RefreshToken> findAllByUser(UserEntity user);
    void deleteAllByUser(UserEntity user);
    void deleteTokenHash
}
