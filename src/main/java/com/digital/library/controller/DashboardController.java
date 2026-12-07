package com.digital.library.controller;

import com.digital.library.dto.response.DashboardResponseDto;
import com.digital.library.service.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Dashboard Management",
        description = "API's for DashBoard and managing seats")
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<DashboardResponseDto> getDashBoardSummary() {

        DashboardResponseDto response =
                dashboardService.getDashboardSummary();

        return ResponseEntity.ok(response);

    }


}
