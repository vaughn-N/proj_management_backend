package com.projectmanagement.controller;

import com.projectmanagement.dto.CommentDTO;
import com.projectmanagement.dto.request.CreateCommentRequest;
import com.projectmanagement.dto.response.ApiResponse;
import com.projectmanagement.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/projects/{projectId}/tickets/{ticketId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<ApiResponse<CommentDTO>> addComment(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId,
            Authentication authentication,
            @Valid @RequestBody CreateCommentRequest request) {
        // Extract user ID from authentication
        UUID userId = UUID.randomUUID(); // Should extract from principal
        CommentDTO comment = commentService.addComment(ticketId, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<CommentDTO>builder()
                        .success(true)
                        .message("Comment added successfully")
                        .data(comment)
                        .build());
    }

    @PostMapping("/{commentId}/replies")
    public ResponseEntity<ApiResponse<CommentDTO>> addReply(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId,
            @PathVariable UUID commentId,
            Authentication authentication,
            @Valid @RequestBody CreateCommentRequest request) {
        // Extract user ID from authentication
        UUID userId = UUID.randomUUID(); // Should extract from principal
        CommentDTO reply = commentService.addReply(ticketId, commentId, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<CommentDTO>builder()
                        .success(true)
                        .message("Reply added successfully")
                        .data(reply)
                        .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CommentDTO>>> getTicketComments(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId) {
        List<CommentDTO> comments = commentService.getCommentsByTicket(ticketId);
        return ResponseEntity.ok(ApiResponse.<List<CommentDTO>>builder()
                .success(true)
                .message("Comments retrieved successfully")
                .data(comments)
                .build());
    }

    @GetMapping("/{commentId}")
    public ResponseEntity<ApiResponse<CommentDTO>> getComment(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId,
            @PathVariable UUID commentId) {
        CommentDTO comment = commentService.getComment(commentId);
        return ResponseEntity.ok(ApiResponse.<CommentDTO>builder()
                .success(true)
                .message("Comment retrieved successfully")
                .data(comment)
                .build());
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable UUID projectId,
            @PathVariable UUID ticketId,
            @PathVariable UUID commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.noContent().build();
    }
}
