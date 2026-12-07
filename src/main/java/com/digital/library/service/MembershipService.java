package com.digital.library.service;

import com.digital.library.dto.request.MembershipRequestDto;
import com.digital.library.dto.response.MembershipResponseDto;

import java.util.List;

public interface MembershipService {

    MembershipResponseDto createMembership(MembershipRequestDto membershipRequestDto);

    MembershipResponseDto getMembershipById(Long membershipId);

    List<MembershipResponseDto> getAllMemberships();

    List<MembershipResponseDto> getMembershipsByStudentId(Long studentId);
}
