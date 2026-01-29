package com.projectmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTimeLogRequest {
    
    @NotBlank(message = "Minutes logged is required")
    private Integer minutesLogged;
    
    private String description;
    
    private LocalDate loggedDate;
}
