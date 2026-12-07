package com.digital.library.service;

import com.digital.library.dto.request.SeatRequestDto;
import com.digital.library.dto.response.SeatResponseDto;

import java.util.List;

public interface SeatService {

    SeatResponseDto addSeat(SeatRequestDto seatRequestDto);

    SeatResponseDto getSeatById(Long seatId);

    List<SeatResponseDto>getAllSeats();

    List<SeatResponseDto>getAllAvailableSeats();

    SeatResponseDto markSeatForMaintenance(Long seatId);

    SeatResponseDto releaseSeatFromMaintenance(Long seatId);
}
