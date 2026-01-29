package com.projectmanagement.controller;

import com.projectmanagement.dto.TeamDTO;
import com.projectmanagement.dto.UserDTO;
import com.projectmanagement.dto.request.CreateTeamRequest;
import com.projectmanagement.dto.request.AddTeamMemberRequest;
import com.projectmanagement.dto.response.ApiResponse;
import com.projectmanagement.entity.User;
import com.projectmanagement.repository.UserRepository;
import com.projectmanagement.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<TeamDTO>> createTeam(
            Authentication authentication,
            @Valid @RequestBody CreateTeamRequest request) {
        User user = userRepository.findByEmail(((UserDetails) authentication.getPrincipal()).getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        TeamDTO team = teamService.createTeam(user.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<TeamDTO>builder()
                        .success(true)
                        .message("Team created successfully")
                        .data(team)
                        .build());
    }

    @GetMapping("/{teamId}")
    public ResponseEntity<ApiResponse<TeamDTO>> getTeam(@PathVariable UUID teamId) {
        TeamDTO team = teamService.getTeamById(teamId);
        return ResponseEntity.ok(ApiResponse.<TeamDTO>builder()
                .success(true)
                .message("Team retrieved successfully")
                .data(team)
                .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TeamDTO>>> getAllTeams(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit) {
        Page<TeamDTO> teams = teamService.getAllTeams(PageRequest.of(page, limit));
        return ResponseEntity.ok(ApiResponse.<Page<TeamDTO>>builder()
                .success(true)
                .message("Teams retrieved successfully")
                .data(teams)
                .build());
    }

    @PatchMapping("/{teamId}")
    public ResponseEntity<ApiResponse<TeamDTO>> updateTeam(
            @PathVariable UUID teamId,
            @Valid @RequestBody CreateTeamRequest request) {
        TeamDTO team = teamService.updateTeam(teamId, request);
        return ResponseEntity.ok(ApiResponse.<TeamDTO>builder()
                .success(true)
                .message("Team updated successfully")
                .data(team)
                .build());
    }

    @DeleteMapping("/{teamId}")
    public ResponseEntity<ApiResponse<Void>> deleteTeam(@PathVariable UUID teamId) {
        teamService.deleteTeam(teamId);
        return ResponseEntity.noContent()
                .build();
    }

    @PostMapping("/{teamId}/members")
    public ResponseEntity<ApiResponse<UserDTO>> addTeamMember(
            @PathVariable UUID teamId,
            @Valid @RequestBody AddTeamMemberRequest request) {
        UserDTO user = teamService.addTeamMember(teamId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<UserDTO>builder()
                        .success(true)
                        .message("Team member added successfully")
                        .data(user)
                        .build());
    }

    @DeleteMapping("/{teamId}/members/{userId}")
    public ResponseEntity<ApiResponse<Void>> removeTeamMember(
            @PathVariable UUID teamId,
            @PathVariable UUID userId) {
        teamService.removeTeamMember(teamId, userId);
        return ResponseEntity.noContent()
                .build();
    }

    @PatchMapping("/{teamId}/members/{userId}")
    public ResponseEntity<ApiResponse<UserDTO>> updateTeamMemberPosition(
            @PathVariable UUID teamId,
            @PathVariable UUID userId,
            @RequestBody UpdatePositionRequest request) {
        UserDTO user = teamService.updateTeamMemberPosition(teamId, userId, request.getPosition());
        return ResponseEntity.ok(ApiResponse.<UserDTO>builder()
                .success(true)
                .message("Team member position updated successfully")
                .data(user)
                .build());
    }

    // Inner class for position update request
    public static class UpdatePositionRequest {
        private String position;

        public String getPosition() {
            return position;
        }

        public void setPosition(String position) {
            this.position = position;
        }
    }
}
