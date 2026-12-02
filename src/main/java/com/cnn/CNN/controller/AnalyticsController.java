package com.cnn.CNN.controller;


import com.cnn.CNN.dto.AnalyticsDto;
import com.cnn.CNN.dto.ApiResponse;
import com.cnn.CNN.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ADMIN')")
public class AnalyticsController {


    private final AnalyticsService analyticsService;


    @GetMapping
    public ResponseEntity<ApiResponse<AnalyticsDto.PlatformStatsResponse>> getPlatformStatistics() {
        AnalyticsDto.PlatformStatsResponse stats = analyticsService.getPlatformStatistics();
        return ResponseEntity.ok(ApiResponse.success(200, "Platform statistics retrieved successfully", stats));
    }


}
