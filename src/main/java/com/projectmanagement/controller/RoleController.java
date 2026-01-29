package com.projectmanagement.controller;

import com.projectmanagement.dto.RoleDTO;
import com.projectmanagement.dto.request.CreateRoleRequest;
import com.projectmanagement.dto.response.ApiResponse;
import com.projectmanagement.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<RoleDTO>> createRole(
            @Valid @RequestBody CreateRoleRequest request) {
        RoleDTO role = roleService.createRole(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<RoleDTO>builder()
                        .success(true)
                        .message("Role created successfully")
                        .data(role)
                        .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<RoleDTO>>> getAllRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "true") boolean isActive) {
        Page<RoleDTO> roles = roleService.getAllRoles(PageRequest.of(page, limit), isActive);
        return ResponseEntity.ok(ApiResponse.<Page<RoleDTO>>builder()
                .success(true)
                .message("Roles retrieved successfully")
                .data(roles)
                .build());
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<ApiResponse<RoleDTO>> getRole(@PathVariable UUID roleId) {
        RoleDTO role = roleService.getRoleById(roleId);
        return ResponseEntity.ok(ApiResponse.<RoleDTO>builder()
                .success(true)
                .message("Role retrieved successfully")
                .data(role)
                .build());
    }

    @PatchMapping("/{roleId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<RoleDTO>> updateRole(
            @PathVariable UUID roleId,
            @Valid @RequestBody CreateRoleRequest request) {
        RoleDTO role = roleService.updateRole(roleId, request);
        return ResponseEntity.ok(ApiResponse.<RoleDTO>builder()
                .success(true)
                .message("Role updated successfully")
                .data(role)
                .build());
    }

    @DeleteMapping("/{roleId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteRole(@PathVariable UUID roleId) {
        roleService.deleteRole(roleId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{roleId}/permissions")
    public ResponseEntity<ApiResponse<RoleController.PermissionsResponse>> getRolePermissions(@PathVariable UUID roleId) {
        RoleController.PermissionsResponse permissions = roleService.getRolePermissions(roleId);
        return ResponseEntity.ok(ApiResponse.<RoleController.PermissionsResponse>builder()
                .success(true)
                .message("Role permissions retrieved successfully")
                .data(permissions)
                .build());
    }

    public static class PermissionsResponse {
        private java.util.List<Permission> permissions;

        public PermissionsResponse(java.util.List<Permission> permissions) {
            this.permissions = permissions;
        }

        public java.util.List<Permission> getPermissions() {
            return permissions;
        }

        public void setPermissions(java.util.List<Permission> permissions) {
            this.permissions = permissions;
        }
    }

    public static class Permission {
        private String name;
        private String description;

        public Permission(String name, String description) {
            this.name = name;
            this.description = description;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}
