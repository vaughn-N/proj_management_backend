package com.projectmanagement.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeLogDTO {
    private UUID id;
    
    @JsonProperty("ticket_id")
    private UUID ticketId;
    
    @JsonProperty("user_id")
    private UUID userId;
    
    @JsonProperty("minutes_logged")
    private Integer minutesLogged;
    
    private String description;
    
    @JsonProperty("logged_date")
    private LocalDate loggedDate;
    
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
