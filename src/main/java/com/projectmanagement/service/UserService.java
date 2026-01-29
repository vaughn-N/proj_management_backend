package com.projectmanagement.service;

import com.projectmanagement.dto.UserDTO;
import com.projectmanagement.dto.request.AssignUserToTeamRequest;
import com.projectmanagement.entity.User;
import com.projectmanagement.exception.DuplicateResourceException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.mapper.EntityMapper;
import com.projectmanagement.repository.TeamRepository;
import com.projectmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityMapper entityMapper;

    public UserDTO getUserById(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return entityMapper.userToDTO(user);
    }

    public UserDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return entityMapper.userToDTO(user);
    }

    public UserDTO assignUserToTeam(UUID userId, AssignUserToTeamRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (request.getTeamId() != null) {
            var team = teamRepository.findById(request.getTeamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + request.getTeamId()));
            user.setTeam(team);
        } else {
            user.setTeam(null);
        }

        if (request.getPosition() != null) {
            user.setPosition(request.getPosition());
        }

        User updatedUser = userRepository.save(user);
        log.info("User {} assigned to team", userId);
        return entityMapper.userToDTO(updatedUser);
    }

    public Page<UserDTO> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(entityMapper::userToDTO);
    }

    public User getUserEntityById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    public User createUser(User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new DuplicateResourceException("User with email " + user.getEmail() + " already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
}
