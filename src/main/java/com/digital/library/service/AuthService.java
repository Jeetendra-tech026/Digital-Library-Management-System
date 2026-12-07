package com.digital.library.service;

import com.digital.library.dto.request.LoginRequestDto;
import com.digital.library.dto.request.RegisterRequestDto;
import com.digital.library.dto.response.AuthResponseDto;

public interface AuthService {

    AuthResponseDto register(RegisterRequestDto request);

    AuthResponseDto login(LoginRequestDto request);
}
