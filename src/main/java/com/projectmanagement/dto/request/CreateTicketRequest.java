package com.projectmanagement.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CreateTicketRequest {
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    
    private String priority = "MEDIUM";
    
    @JsonProperty("story_points")
    private Integer storyPoints;
    
    @JsonProperty("assigned_to")
    private String assignedTo;
    
    @JsonProperty("due_date")
    private LocalDate dueDate;
    
    private Set<String> labels;
}
