package com.projectmanagement.config;

import com.projectmanagement.entity.Role;
import com.projectmanagement.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        try {
            // Check if roles already exist
            if (roleRepository.findByName("USER").isPresent()) {
                log.info("Roles already initialized");
                return;
            }

            log.info("Initializing default roles...");

            // Create USER role
            Role userRole = new Role();
            userRole.setName("USER");
            userRole.setDescription("Standard user role with basic project and ticket access");
            userRole.setIsActive(true);
            roleRepository.save(userRole);
            log.info("Created USER role");

            // Create ADMIN role
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("Administrator with full system access");
            adminRole.setIsActive(true);
            roleRepository.save(adminRole);
            log.info("Created ADMIN role");

            // Create TEAM_LEAD role
            Role teamLeadRole = new Role();
            teamLeadRole.setName("TEAM_LEAD");
            teamLeadRole.setDescription("Team lead with team and project management permissions");
            teamLeadRole.setIsActive(true);
            roleRepository.save(teamLeadRole);
            log.info("Created TEAM_LEAD role");

            // Create PROJECT_MANAGER role
            Role pmRole = new Role();
            pmRole.setName("PROJECT_MANAGER");
            pmRole.setDescription("Project manager with project and ticket management permissions");
            pmRole.setIsActive(true);
            roleRepository.save(pmRole);
            log.info("Created PROJECT_MANAGER role");

            log.info("Default roles initialization completed");
        } catch (Exception e) {
            log.error("Error initializing roles", e);
        }
    }
}


