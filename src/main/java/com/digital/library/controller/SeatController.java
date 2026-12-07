package com.digital.library.controller;

import com.digital.library.dto.request.SeatRequestDto;
import com.digital.library.dto.response.SeatResponseDto;
import com.digital.library.service.SeatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Seat Management",
        description = "API's for addSeat and managing seats")
@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;


    //add a new seat
    @Operation(
            summary= "Add a new seat",
            description = "Creates a new seat record in the library"
    )
    @PostMapping
    public ResponseEntity<SeatResponseDto> addSeat(
            @Valid @RequestBody SeatRequestDto requestDto) {

        SeatResponseDto response= seatService.addSeat(requestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    //2. GetSeat byId

    @GetMapping("/{seatId}")
    public ResponseEntity<SeatResponseDto> getSeatById(
            @PathVariable Long seatId) {

        SeatResponseDto response= seatService.getSeatById(seatId);

        return ResponseEntity.ok(response);
    }

    //Get all seats
    @GetMapping
    public ResponseEntity<List<SeatResponseDto>> getAllSeats() {

        List<SeatResponseDto> response = seatService.getAllSeats();

        return ResponseEntity.ok(response);
    }

    //Get only available seats
    @GetMapping("/available")
    public ResponseEntity<List<SeatResponseDto>> getAvailableSeats() {

        List<SeatResponseDto> response = seatService.getAllAvailableSeats();

        return ResponseEntity.ok(response);
    }


    //Mark seat for maintenance
    @PutMapping("/{seatId}/maintenance")
    public ResponseEntity<SeatResponseDto> markSeatForMaintenance(
            @PathVariable Long seatId) {

        SeatResponseDto response =
                seatService.markSeatForMaintenance(seatId);

        return ResponseEntity.ok(response);
    }


    //Release seat from maintenance
    @PutMapping("/{seatId}/release-maintenance")
    public ResponseEntity<SeatResponseDto> releaseSeatFromMaintenance(
            @PathVariable Long seatId) {

        SeatResponseDto response =
                seatService.releaseSeatFromMaintenance(seatId);

        return ResponseEntity.ok(response);
    }

}
