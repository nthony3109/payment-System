package com.payement.wallet.Services;

import com.payement.wallet.DTOs.LoginReq;
import com.payement.wallet.DTOs.LoginRes;
import com.payement.wallet.DTOs.RegisterUserReq;
import com.payement.wallet.Entity.UserEntity;
import com.payement.wallet.Exceptions.AccountNotFoundException;
import com.payement.wallet.Repo.UserRepo;
import com.payement.wallet.Service.EmailService;
import com.payement.wallet.Service.Implementations.UserServiceImple;
import com.payement.wallet.security.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@Slf4j
public class UserServiceTest {
    @InjectMocks
    UserServiceImple userService;
    @InjectMocks
    EmailService emailService;
    @Mock
    UserRepo repo;
    @Mock
    private RedisTemplate<String, Object> redisTemplate;
    @Mock
    private ValueOperations<String, Object> valueOperations;
    @Mock
    JwtService jwtService;
    @Mock
    UserDetails userDetails;
    @Mock
    AuthenticationManager authenticationManager;
    @Mock
    Authentication authentication;



    @Test
    void  registerUserTest() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        log.info("building user registration request");
        RegisterUserReq user = RegisterUserReq.builder()
                .id(10L)
                .email("chi@gmail.com")
                .lastName("chi")
                .firstName("tony")
                .password("12345")
                .username("mr-t")
                .phoneNumber("07017996873")
                .build();

        when(repo.save(any(UserEntity.class))).thenReturn(UserEntity.builder().id(10L).build());
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        //UserEntity userByNumber = repo.findByPhoneNumber(user.getPhoneNumber()).orElseThrow();
        when(repo.findByPhoneNumber(user.getPhoneNumber())).thenReturn(Optional.ofNullable(UserEntity.builder().id(10L).build()));
        boolean registered = userService.registerUser(user);

        verify(repo).save(any(UserEntity.class));
        verify(redisTemplate).opsForValue().set(any(String.class), any(), any(Duration.class));

    }

    @Test
    void sendmail () {
        String mail = "chibuzoranthonyajibo@gmail.com";
        String otp = "3041";
        emailService.sendOtpByMail(mail,otp);
    }
    @Test
    void shouldLoginSuccessfullyAndGenerateJwtToken() {

        // Arrange
        LoginReq request = new LoginReq("08141593109", "123456ch");

        String expectedToken = "generated-jwt-token";

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(jwtService.generateToken(userDetails))
                .thenReturn(expectedToken);


        // Actual
        LoginRes res = userService.login(request);


        // Assert
        assertEquals(expectedToken, res);

        verify(authenticationManager, times(1))
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        verify(jwtService, times(1))
                .generateToken(userDetails);
    }

    @Test
    void shouldThrowExceptionWhenCredentialsAreInvalid() {

        // Arrange
        LoginReq request = new LoginReq("08141593109", "123456ch");


        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials"));


        // Act & Assert
        BadCredentialsException e = assertThrows(
                BadCredentialsException.class,
                () -> userService.login(request)
        );

        verify(jwtService, never()).generateToken(any(UserDetails.class));
        log.info("test completed {} ",e.getMessage());
    }
}
