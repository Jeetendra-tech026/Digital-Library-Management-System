package com.digital.library.dto.response;

import com.digital.library.enums.SeatStatus;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SeatResponseDto {

    private Long id;
    private Integer seatNumber;
    private SeatStatus seatStatus;
}
