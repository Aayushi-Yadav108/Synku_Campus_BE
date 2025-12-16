package com.synkup.campus.controller;

import com.synkup.campus.dto.request.PostRequest;
import com.synkup.campus.dto.response.ApiResponse;
import com.synkup.campus.model.Post;
import com.synkup.campus.service.CampusService;
import com.synkup.campus.service.PostService;
import com.synkup.campus.util.RequestUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Campus posts - create, get, like, report, delete.
 * Posts can have text and optional image attachments.
 */
@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Post", description = "Campus post management APIs")
public class PostController {

    private final PostService postService;
    private final CampusService campusService;

    /**
     * Creates a new post. Text is required, images are optional.
     * 
     * @param request post content and optional media
     * @return the created post
     */
    @Operation(
        summary = "Create a new post",
        description = "Creates a new campus post with text content and optional media attachments."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Post created successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation error"
        )
    })
    @PostMapping
    public ResponseEntity<ApiResponse<Post>> createPost(
            @Valid @ModelAttribute PostRequest request) {
        log.debug("Received request to create post");
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            log.debug("Creating post for campusId: {}, userId: {}", campus.getId(), userId);
            Post post = postService.createPost(campus.getId(), userId, request);
            log.info("Post created successfully. PostId: {}, CampusId: {}", post.getId(), campus.getId());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Post created successfully", post));
        } catch (Exception e) {
            log.error("Error creating post", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all posts
     * 
     * <p>Retrieves paginated list of posts for the campus.
     * 
     * @param page Page number (default: 0)
     * @param size Page size (default: 10)
     * @return Paginated list of posts
     */
    @Operation(
        summary = "Get all posts",
        description = "Retrieves paginated list of posts for the campus."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Posts retrieved successfully"
        )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<Page<Post>>> getPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            var campus = campusService.getCampusByUserId(userId);
            Pageable pageable = PageRequest.of(page, size);
            Page<Post> posts = postService.getPostsByCampus(campus.getId(), pageable);
            return ResponseEntity.ok(ApiResponse.success(posts));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get post by ID
     * 
     * @param postId Post ID to retrieve
     * @return Post entity
     */
    @Operation(
        summary = "Get post by ID",
        description = "Retrieves post details by post ID."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Post retrieved successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Post not found"
        )
    })
    @GetMapping("/{postId}")
    public ResponseEntity<ApiResponse<Post>> getPostById(@PathVariable String postId) {
        try {
            Post post = postService.getPostById(postId);
            return ResponseEntity.ok(ApiResponse.success(post));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Like a post
     * 
     * <p>Adds a like to a post. Prevents duplicate likes from the same user.
     * 
     * @param postId Post ID to like
     * @return Updated post entity with like count
     */
    @Operation(
        summary = "Like a post",
        description = "Adds a like to a post. Prevents duplicate likes from the same user."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Post liked successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Post not found or already liked"
        )
    })
    @PostMapping("/{postId}/like")
    public ResponseEntity<ApiResponse<Post>> likePost(@PathVariable String postId) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            Post post = postService.likePost(postId, userId);
            return ResponseEntity.ok(ApiResponse.success("Post liked", post));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Report a post
     * 
     * <p>Reports a post for inappropriate content. Prevents duplicate reports from the same user.
     * 
     * @param postId Post ID to report
     * @return Updated post entity with report count
     */
    @Operation(
        summary = "Report a post",
        description = "Reports a post for inappropriate content. Prevents duplicate reports."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Post reported successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Post not found or already reported"
        )
    })
    @PostMapping("/{postId}/report")
    public ResponseEntity<ApiResponse<Post>> reportPost(@PathVariable String postId) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            Post post = postService.reportPost(postId, userId);
            return ResponseEntity.ok(ApiResponse.success("Post reported", post));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete a post
     * 
     * <p>Deletes a post and removes associated media files.
     * 
     * @param postId Post ID to delete
     * @return Success response
     */
    @Operation(
        summary = "Delete a post",
        description = "Deletes a post and removes associated media files."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Post deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Post not found"
        )
    })
    @DeleteMapping("/{postId}")
    public ResponseEntity<ApiResponse<Void>> deletePost(@PathVariable String postId) {
        try {
            postService.deletePost(postId);
            return ResponseEntity.ok(ApiResponse.success("Post deleted successfully", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}

