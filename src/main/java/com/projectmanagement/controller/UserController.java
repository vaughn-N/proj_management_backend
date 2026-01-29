package com.projectmanagement.controller;

import com.projectmanagement.dto.UserDTO;
import com.projectmanagement.dto.request.AssignUserToTeamRequest;
import com.projectmanagement.dto.response.ApiResponse;
import com.projectmanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserDTO>> getUser(@PathVariable UUID userId) {
        UserDTO user = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.<UserDTO>builder()
                .success(true)
                .message("User retrieved successfully")
                .data(user)
                .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserDTO>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit) {
        Page<UserDTO> users = userService.getAllUsers(PageRequest.of(page, limit));
        return ResponseEntity.ok(ApiResponse.<Page<UserDTO>>builder()
                .success(true)
                .message("Users retrieved successfully")
                .data(users)
                .build());
    }

    @PatchMapping("/{userId}/team")
    public ResponseEntity<ApiResponse<UserDTO>> assignUserToTeam(
            @PathVariable UUID userId,
            @Valid @RequestBody AssignUserToTeamRequest request) {
        UserDTO user = userService.assignUserToTeam(userId, request);
        return ResponseEntity.ok(ApiResponse.<UserDTO>builder()
                .success(true)
                .message("User assigned to team successfully")
                .data(user)
                .build());
    }
}
