package com.projectmanagement.mapper;

import com.projectmanagement.dto.*;
import com.projectmanagement.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EntityMapper {

    @Mapping(source = "role.id", target = "roleId")
    @Mapping(source = "team.id", target = "teamId")
    UserDTO userToDTO(User user);

    User userDTOToEntity(UserDTO dto);

    RoleDTO roleToDTO(Role role);

    Role roleDTOToEntity(RoleDTO dto);

    @Mapping(source = "owner.id", target = "ownerId")
    @Mapping(target = "members", expression = "java(team.getMembers().stream().map(User::getId).collect(java.util.stream.Collectors.toSet()))")
    TeamDTO teamToDTO(Team team);

    @Mapping(source = "ownerId", target = "owner.id")
    @Mapping(target = "members", ignore = true)
    Team teamDTOToEntity(TeamDTO dto);

    @Mapping(source = "ownerId", target = "ownerId")
    @Mapping(target = "members", expression = "java(project.getMembers().stream().map(User::getId).collect(java.util.stream.Collectors.toSet()))")
    ProjectDTO projectToDTO(Project project);

    @Mapping(target = "members", ignore = true)
    Project projectDTOToEntity(ProjectDTO dto);

    @Mapping(source = "project.id", target = "projectId")
    @Mapping(source = "assignedTo.id", target = "assignedTo")
    @Mapping(source = "createdBy.id", target = "createdBy")
    @Mapping(target = "status", expression = "java(ticket.getStatus().name())")
    @Mapping(target = "priority", expression = "java(ticket.getPriority().name())")
    TicketDTO ticketToDTO(Ticket ticket);

    @Mapping(target = "status", expression = "java(com.projectmanagement.entity.Ticket.TicketStatus.valueOf(dto.getStatus()))")
    @Mapping(target = "priority", expression = "java(com.projectmanagement.entity.Ticket.TicketPriority.valueOf(dto.getPriority()))")
    @Mapping(target = "assignedTo", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    Ticket ticketDTOToEntity(TicketDTO dto);

    @Mapping(source = "ticket.id", target = "ticketId")
    @Mapping(source = "user.id", target = "userId")
    TimeLogDTO timeLogToDTO(TimeLog timeLog);

    TimeLog timeLogDTOToEntity(TimeLogDTO dto);

    @Mapping(source = "ticket.id", target = "ticketId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(target = "replies", expression = "java(comment.getReplies().stream().map(this::commentToDTO).collect(java.util.stream.Collectors.toSet()))")
    CommentDTO commentToDTO(Comment comment);

    @Mapping(target = "replies", ignore = true)
    Comment commentDTOToEntity(CommentDTO dto);
}
