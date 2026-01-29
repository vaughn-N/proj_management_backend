package com.projectmanagement.controller;

import com.projectmanagement.dto.TimeLogDTO;
import com.projectmanagement.dto.request.CreateTimeLogRequest;
import com.projectmanagement.dto.response.ApiResponse;
import com.projectmanagement.service.TimeLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId}/tickets/{ticketId}/time-logs")
@RequiredArgsConstructor
public class TimeLogController {

    private final TimeLogService timeLogService;

    @PostMapping
    public ResponseEntity<ApiResponse<TimeLogDTO>> logTime(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId,
            Authentication authentication,
            @Valid @RequestBody CreateTimeLogRequest request) {
        // Extract user ID from authentication
        UUID userId = UUID.randomUUID(); // Should extract from principal
        TimeLogDTO timeLog = timeLogService.logTime(ticketId, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<TimeLogDTO>builder()
                        .success(true)
                        .message("Time logged successfully")
                        .data(timeLog)
                        .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TimeLogDTO>>> getTicketTimeLogs(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId) {
        List<TimeLogDTO> timeLogs = timeLogService.getTimeLogsByTicket(ticketId);
        return ResponseEntity.ok(ApiResponse.<List<TimeLogDTO>>builder()
                .success(true)
                .message("Time logs retrieved successfully")
                .data(timeLogs)
                .build());
    }

    @GetMapping("/{timeLogId}")
    public ResponseEntity<ApiResponse<TimeLogDTO>> getTimeLog(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId,
            @PathVariable UUID timeLogId) {
        TimeLogDTO timeLog = timeLogService.getTimeLog(timeLogId);
        return ResponseEntity.ok(ApiResponse.<TimeLogDTO>builder()
                .success(true)
                .message("Time log retrieved successfully")
                .data(timeLog)
                .build());
    }

    @DeleteMapping("/{timeLogId}")
    public ResponseEntity<ApiResponse<Void>> deleteTimeLog(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId,
            @PathVariable UUID timeLogId) {
        timeLogService.deleteTimeLog(timeLogId);
        return ResponseEntity.noContent().build();
    }
}
