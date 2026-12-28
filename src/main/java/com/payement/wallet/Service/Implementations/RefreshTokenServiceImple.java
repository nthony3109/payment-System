package com.payement.wallet.Service.Implementations;

import com.payement.wallet.Enum.Status;
import com.payement.wallet.Repo.RefreshTokenRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImple implements com.payement.wallet.Service.interfaces.RefreshTokenService {
    private final RefreshTokenRepo refreshTokenRepo;

    @Scheduled(cron = "0 0 2 * * *")
    @Override
    public void cleanUpRevokedTokens(Status status) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);

        refreshTokenRepo.deleteOldRevokedTokenHash(Status.INACTIVE, cutoff);
    }

    @Scheduled(cron = "0 15 2 * * *")
    @Override
    public void cleanUpExpiredTokens() {
        LocalDateTime now = LocalDateTime.now();
        refreshTokenRepo.deleteExpiredTokenHash(now);
    }
}
