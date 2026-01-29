package com.projectmanagement.service;

import com.projectmanagement.dto.TeamDTO;
import com.projectmanagement.dto.UserDTO;
import com.projectmanagement.dto.request.CreateTeamRequest;
import com.projectmanagement.dto.request.AddTeamMemberRequest;
import com.projectmanagement.entity.Team;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final EntityMapper entityMapper;

    public TeamDTO createTeam(UUID ownerId, CreateTeamRequest request) {
        if (teamRepository.findByName(request.getName()).isPresent()) {
            throw new DuplicateResourceException("Team with name " + request.getName() + " already exists");
        }

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner user not found"));

        Team team = new Team();
        team.setName(request.getName());
        team.setDescription(request.getDescription());
        team.setOwner(owner);

        Team savedTeam = teamRepository.save(team);
        log.info("Team created: {}", request.getName());
        return entityMapper.teamToDTO(savedTeam);
    }

    public TeamDTO getTeamById(UUID teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + teamId));
        return entityMapper.teamToDTO(team);
    }

    public Page<TeamDTO> getAllTeams(Pageable pageable) {
        return teamRepository.findAll(pageable)
                .map(entityMapper::teamToDTO);
    }

    public TeamDTO updateTeam(UUID teamId, CreateTeamRequest request) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + teamId));

        if (request.getName() != null && !request.getName().equals(team.getName())) {
            if (teamRepository.findByName(request.getName()).isPresent()) {
                throw new DuplicateResourceException("Team with name " + request.getName() + " already exists");
            }
            team.setName(request.getName());
        }

        if (request.getDescription() != null) {
            team.setDescription(request.getDescription());
        }

        Team updatedTeam = teamRepository.save(team);
        log.info("Team updated: {}", teamId);
        return entityMapper.teamToDTO(updatedTeam);
    }

    public void deleteTeam(UUID teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + teamId));
        teamRepository.delete(team);
        log.info("Team deleted: {}", teamId);
    }

    public UserDTO addTeamMember(UUID teamId, AddTeamMemberRequest request) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + teamId));

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setTeam(team);
        if (request.getPosition() != null) {
            user.setPosition(request.getPosition());
        }

        User updatedUser = userRepository.save(user);
        log.info("User {} added to team {}", request.getUserId(), teamId);
        return entityMapper.userToDTO(updatedUser);
    }

    public void removeTeamMember(UUID teamId, UUID userId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + teamId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.getTeam().getId().equals(teamId)) {
            throw new ResourceNotFoundException("User is not a member of this team");
        }

        user.setTeam(null);
        user.setPosition(null);
        userRepository.save(user);
        log.info("User {} removed from team {}", userId, teamId);
    }

    public UserDTO updateTeamMemberPosition(UUID teamId, UUID userId, String position) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found with id: " + teamId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.getTeam().getId().equals(teamId)) {
            throw new ResourceNotFoundException("User is not a member of this team");
        }

        user.setPosition(position);
        User updatedUser = userRepository.save(user);
        log.info("Team member {} position updated", userId);
        return entityMapper.userToDTO(updatedUser);
    }
}
