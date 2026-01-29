package com.projectmanagement.service;

import com.projectmanagement.controller.RoleController;
import com.projectmanagement.dto.RoleDTO;
import com.projectmanagement.dto.request.CreateRoleRequest;
import com.projectmanagement.entity.Role;
import com.projectmanagement.exception.DuplicateResourceException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.mapper.EntityMapper;
import com.projectmanagement.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final EntityMapper entityMapper;

    public RoleDTO createRole(CreateRoleRequest request) {
        if (roleRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicateResourceException("Role with name " + request.getName() + " already exists");
        }

        Role role = new Role();
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        role.setPermissions(request.getPermissions());
        role.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        Role savedRole = roleRepository.save(role);
        log.info("Role created: {}", request.getName());
        return entityMapper.roleToDTO(savedRole);
    }

    public RoleDTO getRoleById(UUID roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));
        return entityMapper.roleToDTO(role);
    }

    public Page<RoleDTO> getAllRoles(Pageable pageable, boolean isActive) {
        // Note: This assumes we'll filter in the repository
        return roleRepository.findAll(pageable)
                .map(entityMapper::roleToDTO);
    }

    public RoleDTO updateRole(UUID roleId, CreateRoleRequest request) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));

        if (request.getName() != null && !request.getName().equals(role.getName())) {
            if (roleRepository.findByName(request.getName()).isPresent()) {
                throw new DuplicateResourceException("Role with name " + request.getName() + " already exists");
            }
            role.setName(request.getName());
        }

        if (request.getDescription() != null) {
            role.setDescription(request.getDescription());
        }

        if (request.getPermissions() != null) {
            role.setPermissions(request.getPermissions());
        }

        if (request.getIsActive() != null) {
            role.setIsActive(request.getIsActive());
        }

        Role updatedRole = roleRepository.save(role);
        log.info("Role updated: {}", roleId);
        return entityMapper.roleToDTO(updatedRole);
    }

    public void deleteRole(UUID roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));
        role.setIsActive(false);
        roleRepository.save(role);
        log.info("Role deleted: {}", roleId);
    }

    public RoleController.PermissionsResponse getRolePermissions(UUID roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found with id: " + roleId));
        
        List<RoleController.Permission> permissions = new ArrayList<>();
        for (String permission : role.getPermissions()) {
            permissions.add(new RoleController.Permission(permission, "Permission: " + permission));
        }
        
        return new RoleController.PermissionsResponse(permissions);
    }
}
