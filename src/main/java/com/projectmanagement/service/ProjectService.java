package com.projectmanagement.service;

import com.projectmanagement.dto.ProjectDTO;
import com.projectmanagement.dto.request.CreateProjectRequest;
import com.projectmanagement.entity.Project;
import com.projectmanagement.entity.User;
import com.projectmanagement.exception.DuplicateResourceException;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.mapper.EntityMapper;
import com.projectmanagement.repository.ProjectRepository;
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
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final EntityMapper entityMapper;

    public ProjectDTO createProject(UUID ownerId, CreateProjectRequest request) {
        if (projectRepository.findByKey(request.getKey()).isPresent()) {
            throw new DuplicateResourceException("Project with key " + request.getKey() + " already exists");
        }

        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setKey(request.getKey());
        project.setOwnerId(ownerId);
        project.setIsActive(true);

        Project savedProject = projectRepository.save(project);
        log.info("Project created: {}", request.getKey());
        return entityMapper.projectToDTO(savedProject);
    }

    public ProjectDTO getProjectById(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        return entityMapper.projectToDTO(project);
    }

    public Page<ProjectDTO> getAllProjects(Pageable pageable) {
        return projectRepository.findAll(pageable)
                .map(entityMapper::projectToDTO);
    }

    public ProjectDTO updateProject(UUID projectId, CreateProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        if (request.getName() != null) {
            project.setName(request.getName());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }

        Project updatedProject = projectRepository.save(project);
        log.info("Project updated: {}", projectId);
        return entityMapper.projectToDTO(updatedProject);
    }

    public void deleteProject(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
        projectRepository.delete(project);
        log.info("Project deleted: {}", projectId);
    }

    public ProjectDTO addProjectMember(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        project.getMembers().add(user);
        Project updatedProject = projectRepository.save(project);
        log.info("User {} added to project {}", userId, projectId);
        return entityMapper.projectToDTO(updatedProject);
    }

    public void removeProjectMember(UUID projectId, UUID userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        project.getMembers().remove(user);
        projectRepository.save(project);
        log.info("User {} removed from project {}", userId, projectId);
    }

    public Project getProjectEntityById(UUID projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));
    }
}
