package com.payement.wallet.Service.interfaces;

import com.payement.wallet.Enum.Status;
import org.springframework.scheduling.annotation.Scheduled;

public interface RefreshTokenService {

    void cleanUpRevokedTokens(Status status);
    
    void cleanUpExpiredTokens();
}
