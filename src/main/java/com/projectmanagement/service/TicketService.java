package com.projectmanagement.service;

import com.projectmanagement.dto.TicketDTO;
import com.projectmanagement.dto.request.CreateTicketRequest;
import com.projectmanagement.dto.request.UpdateTicketRequest;
import com.projectmanagement.entity.Project;
import com.projectmanagement.entity.Ticket;
import com.projectmanagement.entity.Ticket.TicketPriority;
import com.projectmanagement.entity.Ticket.TicketStatus;
import com.projectmanagement.entity.User;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.mapper.EntityMapper;
import com.projectmanagement.repository.ProjectRepository;
import com.projectmanagement.repository.TicketRepository;
import com.projectmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final EntityMapper entityMapper;

    public TicketDTO createTicket(UUID projectId, UUID createdByUserId, CreateTicketRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        User createdBy = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Ticket ticket = new Ticket();
        ticket.setProject(project);
        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());
        ticket.setStatus(TicketStatus.BACKLOG);
        ticket.setPriority(TicketPriority.valueOf(request.getPriority().toUpperCase()));
        ticket.setStoryPoints(request.getStoryPoints());
        ticket.setCreatedBy(createdBy);
        ticket.setDueDate(request.getDueDate());
        ticket.setLabels(request.getLabels());

        if (request.getAssignedTo() != null && !request.getAssignedTo().isEmpty()) {
            User assignedUser = userRepository.findById(UUID.fromString(request.getAssignedTo()))
                    .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
            ticket.setAssignedTo(assignedUser);
        }

        // Generate ticket key
        long ticketCount = project.getTickets().size() + 1;
        ticket.setKey(project.getKey() + "-" + ticketCount);

        Ticket savedTicket = ticketRepository.save(ticket);
        log.info("Ticket created: {}", ticket.getKey());
        return entityMapper.ticketToDTO(savedTicket);
    }

    public TicketDTO getTicketById(UUID ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        return entityMapper.ticketToDTO(ticket);
    }

    public Page<TicketDTO> getTicketsByProject(UUID projectId, Pageable pageable) {
        return ticketRepository.findByProjectId(projectId, pageable)
                .map(entityMapper::ticketToDTO);
    }

    public Page<TicketDTO> getTicketsByAssignee(UUID userId, Pageable pageable) {
        return ticketRepository.findByAssignedToId(userId, pageable)
                .map(entityMapper::ticketToDTO);
    }

    public TicketDTO updateTicket(UUID ticketId, UpdateTicketRequest request) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        if (request.getTitle() != null) {
            ticket.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            ticket.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            ticket.setStatus(TicketStatus.valueOf(request.getStatus().toUpperCase()));
        }
        if (request.getPriority() != null) {
            ticket.setPriority(TicketPriority.valueOf(request.getPriority().toUpperCase()));
        }
        if (request.getStoryPoints() != null) {
            ticket.setStoryPoints(request.getStoryPoints());
        }
        if (request.getAssignedTo() != null && !request.getAssignedTo().isEmpty()) {
            User assignedUser = userRepository.findById(UUID.fromString(request.getAssignedTo()))
                    .orElseThrow(() -> new ResourceNotFoundException("Assigned user not found"));
            ticket.setAssignedTo(assignedUser);
        }
        if (request.getDueDate() != null) {
            ticket.setDueDate(request.getDueDate());
        }
        if (request.getLabels() != null) {
            ticket.setLabels(request.getLabels());
        }

        Ticket updatedTicket = ticketRepository.save(ticket);
        log.info("Ticket updated: {}", ticketId);
        return entityMapper.ticketToDTO(updatedTicket);
    }

    public void deleteTicket(UUID ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));
        ticketRepository.delete(ticket);
        log.info("Ticket deleted: {}", ticketId);
    }
}
