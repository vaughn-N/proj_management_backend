package com.projectmanagement.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.projectmanagement.entity.Ticket;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketDTO {
    private UUID id;
    
    @JsonProperty("project_id")
    private UUID projectId;
    
    private String key;
    private String title;
    private String description;
    private String status;
    private String priority;
    
    @JsonProperty("story_points")
    private Integer storyPoints;
    
    @JsonProperty("assigned_to")
    private UUID assignedTo;
    
    @JsonProperty("created_by")
    private UUID createdBy;
    
    @JsonProperty("due_date")
    private LocalDate dueDate;
    
    private Set<String> labels;
    
    @JsonProperty("created_at")
    private LocalDateTime createdAt;
    
    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}
