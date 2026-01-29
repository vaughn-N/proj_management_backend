package com.projectmanagement.service;

import com.projectmanagement.dto.ProjectDTO;
import com.projectmanagement.dto.request.CreateProjectRequest;
import com.projectmanagement.entity.Project;
import com.projectmanagement.exception.DuplicateResourceException;
import com.projectmanagement.mapper.EntityMapper;
import com.projectmanagement.repository.ProjectRepository;
import com.projectmanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EntityMapper entityMapper;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void createProject_success() {
        UUID ownerId = UUID.randomUUID();
        CreateProjectRequest req = CreateProjectRequest.builder()
                .name("My Project")
                .description("desc")
                .key("MP")
                .build();

        when(projectRepository.findByKey("MP")).thenReturn(Optional.empty());

        Project saved = new Project();
        saved.setId(UUID.randomUUID());
        saved.setName(req.getName());
        saved.setDescription(req.getDescription());
        saved.setKey(req.getKey());
        saved.setOwnerId(ownerId);

        when(projectRepository.save(any(Project.class))).thenReturn(saved);

        ProjectDTO dto = ProjectDTO.builder()
                .id(saved.getId())
                .name(saved.getName())
                .description(saved.getDescription())
                .key(saved.getKey())
                .ownerId(ownerId)
                .build();

        when(entityMapper.projectToDTO(saved)).thenReturn(dto);

        ProjectDTO result = projectService.createProject(ownerId, req);

        assertNotNull(result);
        assertEquals(saved.getId(), result.getId());
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void createProject_duplicateKey_throws() {
        UUID ownerId = UUID.randomUUID();
        CreateProjectRequest req = CreateProjectRequest.builder()
                .name("My Project")
                .description("desc")
                .key("MP")
                .build();

        when(projectRepository.findByKey("MP")).thenReturn(Optional.of(new Project()));

        assertThrows(DuplicateResourceException.class, () -> projectService.createProject(ownerId, req));
        verify(projectRepository, never()).save(any());
    }

    @Test
    void getAllProjects_returnsPage() {
        var page = new PageImpl<Project>(java.util.List.of());
        when(projectRepository.findAll(PageRequest.of(0, 10))).thenReturn(page);

        var result = projectService.getAllProjects(PageRequest.of(0, 10));

        assertNotNull(result);
    }
}
