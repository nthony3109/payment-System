package com.payement.wallet.Controller;

import com.payement.wallet.DTOs.LoginReq;
import com.payement.wallet.DTOs.LoginRes;
import com.payement.wallet.DTOs.RegisterUserReq;
import com.payement.wallet.Entity.UserEntity;
import com.payement.wallet.Service.interfaces.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;


    @PostMapping("/register")
    @Operation(summary = "api to register a new user")
    public ResponseEntity<?> registerNewUser(@RequestBody RegisterUserReq req){
        boolean registered = userService.registerUser(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(registered);
    }
    @PostMapping("/login")
    @Operation(summary = "api for login")
    public ResponseEntity<LoginRes> loginUser(@RequestBody @Valid LoginReq req) {
        LoginRes res = userService.login(req);
        return ResponseEntity.status(HttpStatus.OK).body(res);
    }


}
