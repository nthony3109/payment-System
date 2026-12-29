package com.payement.wallet.Service.Implementations;

import com.payement.wallet.DTOs.RenewTokenRes;
import com.payement.wallet.Entity.RefreshToken;
import com.payement.wallet.Entity.UserEntity;
import com.payement.wallet.Enum.Status;
import com.payement.wallet.Repo.RefreshTokenRepo;
import com.payement.wallet.security.CustomerPrincipal;
import com.payement.wallet.security.JwtService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImple implements com.payement.wallet.Service.interfaces.RefreshTokenService {

    private final RefreshTokenRepo refreshTokenRepo;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Value("${jwt.refresh-exp}")
    private long refreshTokenExpr;

    private final JwtService jwtService;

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

    @Transactional
    public String generateRefreshToken(UserEntity user) {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        //convert token into a url safe token
        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
        String tokenHash = hashRefreshToken(rawToken);
        LocalDateTime now = LocalDateTime.now();
        RefreshToken refreshToken = RefreshToken.builder()
                .tokenHash(tokenHash)
                .user(user)
                .expiredAt(now.plusSeconds(refreshTokenExpr/1000))
                .status(Status.ACTIVE)
                .build();
        refreshTokenRepo.save(refreshToken);
        return rawToken;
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

    public void revokeRefreshToken(String token) {
        String tokenHash = hashRefreshToken(token);
        refreshTokenRepo.findByTokenHash(tokenHash)
                .ifPresent(refreshToken -> {refreshToken.setStatus(Status.INACTIVE);
                refreshToken.setRevokedAt(LocalDateTime.now());
                refreshTokenRepo.save(refreshToken);
                });
    }

    @Transactional
    public RenewTokenRes generateNewTokens(String refreshToken) {
        String hashToken = hashRefreshToken(refreshToken);

        RefreshToken token = refreshTokenRepo.findByTokenHash(hashToken)
                .orElseThrow(() -> new BadCredentialsException("invalid token"));
        if (token.getStatus() != Status.ACTIVE || !token.getExpiredAt().isAfter(LocalDateTime.now()))  {
            throw new BadCredentialsException("the token is revoked already");
        }
        if (token.getUser().getStatus() != Status.ACTIVE) {
            throw new BadCredentialsException("not an active user");
        }
        UserEntity user = token.getUser();
        token.setRevokedAt(LocalDateTime.now());
        token.setStatus(Status.INACTIVE);
        refreshTokenRepo.save(token);

        String newRefreshToken = generateRefreshToken(user);
        String newAccessToken = jwtService.generateToken(new CustomerPrincipal(user));
        return RenewTokenRes.builder()
                .newAccessToken(newAccessToken)
                .newRefreshToken(newRefreshToken)
                .build();
    }
}
