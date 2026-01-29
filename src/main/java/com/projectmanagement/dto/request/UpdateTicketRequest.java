package com.projectmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTicketRequest {
    
    private String title;
    
    private String description;
    
    private String status;
    
    private String priority;
    
    private Integer storyPoints;
    
    private String assignedTo;
    
    private LocalDate dueDate;
    
    private Set<String> labels;
}
