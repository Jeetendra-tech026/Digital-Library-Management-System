package com.digital.library.service.impl;

import com.digital.library.dto.request.SeatRequestDto;
import com.digital.library.dto.response.SeatResponseDto;
import com.digital.library.entity.Seat;
import com.digital.library.enums.SeatStatus;
import com.digital.library.repository.SeatRepository;
import com.digital.library.service.SeatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatServiceImpl implements SeatService {

    private final SeatRepository seatRepository;


    @Override
    @Transactional
    public SeatResponseDto addSeat(SeatRequestDto seatRequestDto) {

        Integer seatNumber = seatRequestDto.getSeatNumber();

        //Validate seat number
        if(seatNumber == null || seatNumber < 1 || seatNumber >100) {
            throw new IllegalArgumentException("Seat number must be between 1 and 100");
        }

        //check duplicate seat Number
        if (seatRepository.existsBySeatNumber(seatNumber)) {
            throw new IllegalArgumentException("Seat Number already exists" + seatNumber);
        }

        //Check maximum library capacity
        if(seatRepository.count() >= 100) {
            throw new IllegalArgumentException("Library capacity is limited to 100 seats");
        }

        Seat seat = new Seat();

        seat.setSeatNumber(seatNumber);

        //New seats are always Available
        //Membership Service will manage OCCUPIED status when a student reserves a seat
        seat.setStatus(SeatStatus.AVAILABLE);

        Seat savedSeat= seatRepository.save(seat);

        return mapToResponseDto(savedSeat);
    }

    @Override
    @Transactional(readOnly = true)
    public SeatResponseDto getSeatById(Long seatId) {

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Seat not found with id: " + seatId));
        return mapToResponseDto(seat);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponseDto> getAllSeats() {

        return seatRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeatResponseDto> getAllAvailableSeats() {

        return seatRepository.findByStatus(SeatStatus.AVAILABLE)
                .stream()
                .map(this::mapToResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public SeatResponseDto markSeatForMaintenance(Long seatId) {

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() ->
                        new IllegalArgumentException(("Seat not found with id: " + seatId)));

        if(seat.getStatus() == SeatStatus.OCCUPIED) {
            throw new IllegalArgumentException("Occupied seat cannot be marked for maintenance");
        }

        if(seat.getStatus() == SeatStatus.MAINTENANCE) {
            throw new IllegalArgumentException(("Seat is already marked for maintenance"));
        }

        seat.setStatus(SeatStatus.MAINTENANCE);

        Seat updatedSeat = seatRepository.save(seat);

        return mapToResponseDto(updatedSeat);

    }

    @Override
    @Transactional
    public SeatResponseDto releaseSeatFromMaintenance(Long seatId) {

        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Seat not found with id: " + seatId));

        if(seat.getStatus() != SeatStatus.MAINTENANCE) {
            throw new IllegalArgumentException("Seat is not marked for maintenance");
        }

        seat.setStatus(SeatStatus.AVAILABLE);

        Seat updatedSeat = seatRepository.save(seat);

        return mapToResponseDto(updatedSeat);

    }

    //Entity to Response DTO conversion
    private SeatResponseDto mapToResponseDto(Seat seat) {

        SeatResponseDto responseDto = new SeatResponseDto();

        responseDto.setId(seat.getId());
        responseDto.setSeatNumber(seat.getSeatNumber());
        responseDto.setSeatStatus(seat.getStatus());

        return responseDto;
    }
}
