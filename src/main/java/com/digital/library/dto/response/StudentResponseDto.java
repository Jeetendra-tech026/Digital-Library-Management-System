package com.digital.library.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentResponseDto {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String address;
}
