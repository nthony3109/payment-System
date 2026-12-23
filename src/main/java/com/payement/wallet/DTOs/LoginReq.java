package com.payement.wallet.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record LoginReq(@NotBlank String phoneNumber, @NotBlank String password) {
}
