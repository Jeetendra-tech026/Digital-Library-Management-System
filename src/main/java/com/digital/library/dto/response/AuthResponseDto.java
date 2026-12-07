package com.digital.library.dto.response;

import com.digital.library.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthResponseDto {

    private String accessToken;

    private String tokenType;

    private String email;

    private Role role;

    private long expiresIn;

}
