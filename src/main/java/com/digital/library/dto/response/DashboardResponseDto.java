package com.digital.library.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DashboardResponseDto {

    private long totalSeats;
    private long occupiedSeats;
    private long availableSeats;
    private long maintenanceSeats;
    private long totalStudents;
    private long activeMemberships;

    private BigDecimal totalFeesCollected;

    private BigDecimal pendingFees;
}
