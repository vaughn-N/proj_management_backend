package com.projectmanagement.service;

import com.projectmanagement.dto.CommentDTO;
import com.projectmanagement.dto.request.CreateCommentRequest;
import com.projectmanagement.entity.Comment;
import com.projectmanagement.entity.Ticket;
import com.projectmanagement.entity.User;
import com.projectmanagement.exception.ResourceNotFoundException;
import com.projectmanagement.mapper.EntityMapper;
import com.projectmanagement.repository.CommentRepository;
import com.projectmanagement.repository.TicketRepository;
import com.projectmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final EntityMapper entityMapper;

    public CommentDTO addComment(UUID ticketId, UUID userId, CreateCommentRequest request) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Comment comment = new Comment();
        comment.setTicket(ticket);
        comment.setUser(user);
        comment.setContent(request.getContent());

        Comment savedComment = commentRepository.save(comment);
        log.info("Comment added to ticket {}", ticketId);
        return entityMapper.commentToDTO(savedComment);
    }

    public CommentDTO addReply(UUID ticketId, UUID parentCommentId, UUID userId, CreateCommentRequest request) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found"));

        Comment parentComment = commentRepository.findById(parentCommentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent comment not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Comment reply = new Comment();
        reply.setTicket(ticket);
        reply.setUser(user);
        reply.setContent(request.getContent());
        reply.setParentComment(parentComment);

        Comment savedReply = commentRepository.save(reply);
        log.info("Reply added to comment {}", parentCommentId);
        return entityMapper.commentToDTO(savedReply);
    }

    public CommentDTO getComment(UUID commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        return entityMapper.commentToDTO(comment);
    }

    public List<CommentDTO> getCommentsByTicket(UUID ticketId) {
        return commentRepository.findByTicketIdAndParentCommentIsNull(ticketId)
                .stream()
                .map(entityMapper::commentToDTO)
                .collect(Collectors.toList());
    }

    public void deleteComment(UUID commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        commentRepository.delete(comment);
        log.info("Comment deleted: {}", commentId);
    }
}
