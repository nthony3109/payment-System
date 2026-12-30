package com.payement.wallet.Services;

import com.payement.wallet.Entity.RefreshToken;
import com.payement.wallet.Entity.UserEntity;
import com.payement.wallet.Enum.Status;
import com.payement.wallet.Repo.RefreshTokenRepo;
import com.payement.wallet.Service.interfaces.RefreshTokenService;
import com.payement.wallet.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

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

    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(refreshTokenService,"refresshExp", 604800000L);

        user = new UserEntity();
        user.setId(1L);
        user.setPhoneNumber("08141593109");
        user.setRole("user");
        user.setStatus(Status.ACTIVE);

        refreshTokenEntity = RefreshToken.builder()
                .id(1L)
                .user(user)
                .tokenHash("chib-bu-zor")
                .createdAt(LocalDateTime.now())
                .status(Status.ACTIVE)
                .build();
    }

}
