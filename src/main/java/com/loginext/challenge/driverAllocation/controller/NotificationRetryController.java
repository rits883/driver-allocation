package com.loginext.challenge.driverAllocation.notification.retry;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@Profile("local")
@RequiredArgsConstructor
@RequestMapping("/internal/notifications")
public class NotificationRetryController {

    private final NotificationRetryService retryService;

    @PostMapping("/{notificationId}/retry")
    public ResponseEntity<Map<String, Object>> retry(@PathVariable UUID notificationId, @Valid @RequestBody RetryRequest request) {

        UUID retryId = retryService.requestRetry(notificationId, "local-operator", request.reason());

        return ResponseEntity.accepted().body(Map.of("retryId", retryId, "notificationId", notificationId, "status", "PENDING"));
    }

    public record RetryRequest(

            @NotBlank @Size(max = 1000) String reason

    ) {
    }
}