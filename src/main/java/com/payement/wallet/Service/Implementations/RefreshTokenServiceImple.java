package com.payement.wallet.Service.Implementations;

import com.payement.wallet.Enum.Status;
import com.payement.wallet.Repo.RefreshTokenRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;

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

    private String hashRefreshToken(String RefreshToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(RefreshToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 Algo not available", e);
        }
    }
}
