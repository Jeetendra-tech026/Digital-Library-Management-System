package com.digital.library.controller;

import com.digital.library.dto.request.MembershipRequestDto;
import com.digital.library.dto.response.MembershipResponseDto;
import com.digital.library.service.MembershipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Tag(name = "Membership Management",
        description = "API's for Membership and managing seats")
@RestController
@RequestMapping("/api/memberships")
@RequiredArgsConstructor
public class MembershipController {

    private final MembershipService membershipService;


    //1. Create a new membership
    @Operation(
            summary= "create membership",
            description = "Creates a new membership in the library"
    )
    @PostMapping
    public ResponseEntity<MembershipResponseDto> creatMembership(
            @Valid @RequestBody MembershipRequestDto membershipRequestDto) {

        MembershipResponseDto responseDto= membershipService.createMembership(membershipRequestDto);

        return new ResponseEntity<>(responseDto, HttpStatus.CREATED);
    }


    //2. Get Membership ById
    @GetMapping("/{membershipId}")
    public ResponseEntity<MembershipResponseDto> getMembershipById(
            @PathVariable Long membershipId) {

        MembershipResponseDto response =
                membershipService.getMembershipById(membershipId);

        return  ResponseEntity.ok(response);
    }

    //3. Get all Membership
    @GetMapping
    public ResponseEntity<List<MembershipResponseDto>> getAllMembership() {

        List<MembershipResponseDto> response =
                membershipService.getAllMemberships();

        System.out.println("====get All Membership=========================");

        return ResponseEntity.ok(response);
    }


    //4. Get memberShip by StudentId
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<MembershipResponseDto>> getMembershipByStudentId(
            @PathVariable Long studentId) {

        List<MembershipResponseDto> response = membershipService.getMembershipsByStudentId(studentId);

        return ResponseEntity.ok(response);
    }
}
