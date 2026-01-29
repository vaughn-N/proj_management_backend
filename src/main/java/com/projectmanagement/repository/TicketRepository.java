package com.projectmanagement.repository;

import com.projectmanagement.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, UUID> {
    Page<Ticket> findByProjectId(UUID projectId, Pageable pageable);
    Page<Ticket> findByAssignedToId(UUID userId, Pageable pageable);
    Page<Ticket> findByStatus(String status, Pageable pageable);
}
