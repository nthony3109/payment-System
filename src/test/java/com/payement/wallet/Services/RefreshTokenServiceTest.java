package com.payement.wallet.Services;

import com.payement.wallet.Entity.RefreshToken;
import com.payement.wallet.Entity.UserEntity;
import com.payement.wallet.Repo.RefreshTokenRepo;
import com.payement.wallet.Service.interfaces.RefreshTokenService;
import com.payement.wallet.security.JwtService;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenServiceTest {
    @Mock
    private RefreshTokenRepo refreshTokenRepo;
    @Mock
    JwtService jwtService;
    @InjectMocks
    private RefreshTokenService refreshTokenService;
    private UserEntity user;
    private RefreshToken refreshTokenEntity;

}
