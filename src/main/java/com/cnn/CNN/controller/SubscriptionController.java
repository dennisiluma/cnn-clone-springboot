package com.cnn.CNN.controller;


import com.cnn.CNN.dto.ApiResponse;
import com.cnn.CNN.dto.SubscriptionDto;
import com.cnn.CNN.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {


    private final SubscriptionService subscriptionService;


    @PostMapping("/subscribe")
    public ResponseEntity<ApiResponse<SubscriptionDto.Response>> subscribe(
            @Valid @RequestBody SubscriptionDto.SubscribeRequest request) {
        SubscriptionDto.Response response = subscriptionService.subscribe(request);
        return ResponseEntity.ok(ApiResponse.success(201, "Successfully subscribed to CNN News Alerts!", response));
    }

    @PostMapping("/unsubscribe")
    public ResponseEntity<ApiResponse<?>> unsubscribe(@RequestParam String email) {
        subscriptionService.unsubscribe(email);
        return ResponseEntity.ok(ApiResponse.success(200, "Successfully unsubscribed from newsletters.", null));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<List<SubscriptionDto.Response>>> getAllSubscribers() {
        List<SubscriptionDto.Response> subscribers = subscriptionService.getAllActiveSubscribers();
        return ResponseEntity.ok(ApiResponse.success(200, "Active subscribers retrieved successfully", subscribers));
    }
}













