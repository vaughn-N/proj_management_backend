package com.projectmanagement.controller;

import com.projectmanagement.dto.TicketDTO;
import com.projectmanagement.dto.request.CreateTicketRequest;
import com.projectmanagement.dto.request.UpdateTicketRequest;
import com.projectmanagement.dto.response.ApiResponse;
import com.projectmanagement.service.TicketService;
import com.projectmanagement.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId}/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<TicketDTO>> createTicket(
            @PathVariable UUID projectId,
            Authentication authentication,
            @Valid @RequestBody CreateTicketRequest request) {
        // Extract user ID from authentication
        String email = authentication.getName();
        UUID userId = userRepository.findByEmail(email)
                .map(user -> user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        TicketDTO ticket = ticketService.createTicket(projectId, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<TicketDTO>builder()
                        .success(true)
                        .message("Ticket created successfully")
                        .data(ticket)
                        .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TicketDTO>>> getProjectTickets(
            @PathVariable UUID projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit) {
        Page<TicketDTO> tickets = ticketService.getTicketsByProject(projectId, PageRequest.of(page, limit));
        return ResponseEntity.ok(ApiResponse.<Page<TicketDTO>>builder()
                .success(true)
                .message("Tickets retrieved successfully")
                .data(tickets)
                .build());
    }

    @GetMapping("/{ticketId}")
    public ResponseEntity<ApiResponse<TicketDTO>> getTicket(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId) {
        TicketDTO ticket = ticketService.getTicketById(ticketId);
        return ResponseEntity.ok(ApiResponse.<TicketDTO>builder()
                .success(true)
                .message("Ticket retrieved successfully")
                .data(ticket)
                .build());
    }

    @PatchMapping("/{ticketId}")
    public ResponseEntity<ApiResponse<TicketDTO>> updateTicket(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId,
            @Valid @RequestBody UpdateTicketRequest request) {
        TicketDTO ticket = ticketService.updateTicket(ticketId, request);
        return ResponseEntity.ok(ApiResponse.<TicketDTO>builder()
                .success(true)
                .message("Ticket updated successfully")
                .data(ticket)
                .build());
    }

    @DeleteMapping("/{ticketId}")
    public ResponseEntity<ApiResponse<Void>> deleteTicket(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId) {
        ticketService.deleteTicket(ticketId);
        return ResponseEntity.noContent().build();
    }
}
