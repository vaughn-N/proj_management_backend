package com.projectmanagement.service;

import com.projectmanagement.dto.TimeLogDTO;
import com.projectmanagement.dto.request.CreateTimeLogRequest;
import com.projectmanagement.entity.Ticket;
import com.projectmanagement.entity.TimeLog;
import com.projectmanagement.entity.User;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.mapper.EntityMapper;
import com.projectmanagement.repository.TicketRepository;
import com.projectmanagement.repository.TimeLogRepository;
import com.projectmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class TimeLogService {

    private final TimeLogRepository timeLogRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final EntityMapper entityMapper;

    public TimeLogDTO logTime(UUID ticketId, UUID userId, CreateTimeLogRequest request) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        TimeLog timeLog = new TimeLog();
        timeLog.setTicket(ticket);
        timeLog.setUser(user);
        timeLog.setMinutesLogged(request.getMinutesLogged());
        timeLog.setDescription(request.getDescription());
        timeLog.setLoggedDate(request.getLoggedDate() != null ? request.getLoggedDate() : LocalDate.now());

        TimeLog savedTimeLog = timeLogRepository.save(timeLog);
        log.info("Time logged for ticket {}: {} minutes", ticketId, request.getMinutesLogged());
        return entityMapper.timeLogToDTO(savedTimeLog);
    }

    public TimeLogDTO getTimeLog(UUID timeLogId) {
        TimeLog timeLog = timeLogRepository.findById(timeLogId)
                .orElseThrow(() -> new ResourceNotFoundException("Time log not found"));
        return entityMapper.timeLogToDTO(timeLog);
    }

    public List<TimeLogDTO> getTimeLogsByTicket(UUID ticketId) {
        return timeLogRepository.findByTicketId(ticketId)
                .stream()
                .map(entityMapper::timeLogToDTO)
                .collect(Collectors.toList());
    }

    public List<TimeLogDTO> getTimeLogsByUser(UUID userId) {
        return timeLogRepository.findByUserId(userId)
                .stream()
                .map(entityMapper::timeLogToDTO)
                .collect(Collectors.toList());
    }

    public Integer getTotalMinutesLogged(UUID ticketId) {
        Integer total = timeLogRepository.getTotalMinutesLoggedForTicket(ticketId);
        return total != null ? total : 0;
    }

    public void deleteTimeLog(UUID timeLogId) {
        TimeLog timeLog = timeLogRepository.findById(timeLogId)
                .orElseThrow(() -> new ResourceNotFoundException("Time log not found"));
        timeLogRepository.delete(timeLog);
        log.info("Time log deleted: {}", timeLogId);
    }
}
