package com.synkup.campus.controller;

import com.synkup.campus.dto.response.ApiResponse;
import com.synkup.campus.dto.response.NotificationGroupResponse;
import com.synkup.campus.dto.response.NotificationResponse;
import com.synkup.campus.model.Notification;
import com.synkup.campus.service.NotificationService;
import com.synkup.campus.util.RequestUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Notification endpoints. Groups them by New, Today, and Older.
 * Can mark individual or all notifications as read.
 */
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Notification", description = "Notification system APIs")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Gets all notifications with pagination.
     * 
     * @param page page number
     * @param size page size
     */
    @Operation(
        summary = "Get all notifications",
        description = "Retrieves paginated list of all notifications for the authenticated user."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Notifications retrieved successfully"
        )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<Page<Notification>>> getNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.debug("Received request to get notifications. Page: {}, Size: {}", page, size);
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            Pageable pageable = PageRequest.of(page, size);
            Page<Notification> notifications = notificationService.getNotificationsByUser(userId, pageable);
            log.info("Retrieved {} notifications for userId: {}", notifications.getTotalElements(), userId);
            return ResponseEntity.ok(ApiResponse.success(notifications));
        } catch (Exception e) {
            log.error("Error retrieving notifications", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while loading notifications. Please try again."));
        }
    }

    /**
     * Get grouped notifications (New, Today, Older)
     * 
     * <p>Returns notifications categorized into:
     * <ul>
     *   <li>New: Unread notifications</li>
     *   <li>Today: Today's notifications</li>
     *   <li>Older: Previous notifications</li>
     * </ul>
     * 
     * @param limit Maximum number of older notifications to return (default: 50)
     * @return Grouped notifications response
     */
    @Operation(
        summary = "Get grouped notifications",
        description = "Retrieves notifications grouped by category (New, Today, Older). " +
                     "Optimized for frontend display with formatted time ago and user information."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Grouped notifications retrieved successfully"
        )
    })
    @GetMapping("/grouped")
    public ResponseEntity<ApiResponse<NotificationGroupResponse>> getGroupedNotifications(
            @RequestParam(defaultValue = "50") int limit) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            NotificationGroupResponse grouped = notificationService.getGroupedNotifications(userId, limit);
            return ResponseEntity.ok(ApiResponse.success(grouped));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while loading notifications. Please try again."));
        }
    }

    /**
     * Get notifications as response DTOs
     * 
     * <p>Retrieves notifications with formatted fields including time ago and category.
     * 
     * @param limit Maximum number of notifications to return (default: 50)
     * @return List of notification responses with formatted fields
     */
    @Operation(
        summary = "Get notifications list",
        description = "Retrieves notifications with formatted fields including time ago and category."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Notifications retrieved successfully"
        )
    })
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getNotificationsList(
            @RequestParam(defaultValue = "50") int limit) {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            List<NotificationResponse> notifications = notificationService.getNotificationsAsResponse(userId, limit);
            return ResponseEntity.ok(ApiResponse.success(notifications));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while loading notifications. Please try again."));
        }
    }

    /**
     * Get unread notifications
     * 
     * <p>Retrieves all unread notifications for the authenticated user.
     * 
     * @return List of unread notifications
     */
    @Operation(
        summary = "Get unread notifications",
        description = "Retrieves all unread notifications for the authenticated user."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Unread notifications retrieved successfully"
        )
    })
    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<Notification>>> getUnreadNotifications() {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            List<Notification> notifications = notificationService.getUnreadNotifications(userId);
            return ResponseEntity.ok(ApiResponse.success(notifications));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while loading notifications. Please try again."));
        }
    }

    /**
     * Get today's notifications
     * 
     * <p>Retrieves all notifications created today (read and unread).
     * 
     * @return List of today's notifications
     */
    @Operation(
        summary = "Get today's notifications",
        description = "Retrieves all notifications created today (read and unread)."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Today's notifications retrieved successfully"
        )
    })
    @GetMapping("/today")
    public ResponseEntity<ApiResponse<List<Notification>>> getTodayNotifications() {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            List<Notification> notifications = notificationService.getTodayNotifications(userId);
            return ResponseEntity.ok(ApiResponse.success(notifications));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while loading notifications. Please try again."));
        }
    }

    /**
     * Get unread notification count
     * 
     * <p>Retrieves the count of unread notifications. Used for badge display.
     * 
     * @return Count of unread notifications
     */
    @Operation(
        summary = "Get unread notification count",
        description = "Retrieves the count of unread notifications. Used for badge display."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Count retrieved successfully"
        )
    })
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            long count = notificationService.getUnreadCount(userId);
            return ResponseEntity.ok(ApiResponse.success(count));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while loading notification count."));
        }
    }

    /**
     * Mark single notification as read
     * 
     * <p>Marks a specific notification as read.
     * 
     * @param notificationId Notification ID to mark as read
     * @return Updated notification entity
     */
    @Operation(
        summary = "Mark notification as read",
        description = "Marks a specific notification as read."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Notification marked as read"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Notification not found"
        )
    })
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<Notification>> markAsRead(@PathVariable String notificationId) {
        try {
            Notification notification = notificationService.markAsRead(notificationId);
            return ResponseEntity.ok(ApiResponse.success("Notification marked as read", notification));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while updating the notification."));
        }
    }

    /**
     * Mark all notifications as read
     * 
     * <p>Marks all unread notifications for the authenticated user as read.
     * 
     * @return Success response
     */
    @Operation(
        summary = "Mark all notifications as read",
        description = "Marks all unread notifications for the authenticated user as read."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "All notifications marked as read"
        )
    })
    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead() {
        try {
            String userId = RequestUtil.getUserIdFromHeader();
            notificationService.markAllAsRead(userId);
            return ResponseEntity.ok(ApiResponse.success("All notifications marked as read", null));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("An error occurred while updating notifications."));
        }
    }
}

