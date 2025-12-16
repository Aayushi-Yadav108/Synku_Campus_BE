package com.synkup.campus.service;

import com.synkup.campus.dto.response.NotificationGroupResponse;
import com.synkup.campus.dto.response.NotificationResponse;
import com.synkup.campus.model.Notification;
import com.synkup.campus.model.enums.NotificationType;
import com.synkup.campus.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public Notification createNotification(String userId, String campusId, NotificationType type, 
                                          String title, String message, String relatedEntityId, 
                                          String userPhotoUrl, String userName) {
        Notification notification = Notification.builder()
                .userId(userId)
                .campusId(campusId)
                .type(type)
                .title(title)
                .message(message)
                .relatedEntityId(relatedEntityId)
                .userPhotoUrl(userPhotoUrl)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();

        Notification saved = notificationRepository.save(notification);
        log.info("Notification created: {} for user: {}", type, userId);
        return saved;
    }

    /**
     * Create notification with default values (backward compatibility)
     */
    @Transactional
    public Notification createNotification(String userId, String campusId, NotificationType type, 
                                          String title, String message, String relatedEntityId) {
        return createNotification(userId, campusId, type, title, message, relatedEntityId, null, null);
    }

    public Page<Notification> getNotificationsByUser(String userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public List<Notification> getUnreadNotifications(String userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }

    public List<Notification> getTodayNotifications(String userId) {
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return notificationRepository.findByUserIdAndCreatedAtAfterOrderByCreatedAtDesc(userId, today);
    }

    /**
     * Get grouped notifications (New, Today, Older)
     */
    public NotificationGroupResponse getGroupedNotifications(String userId, int limit) {
        List<Notification> allNotifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
        
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        
        List<NotificationResponse> newNotifications = new ArrayList<>();
        List<NotificationResponse> todayNotifications = new ArrayList<>();
        List<NotificationResponse> olderNotifications = new ArrayList<>();
        
        for (Notification notification : allNotifications) {
            NotificationResponse response = buildNotificationResponse(notification);
            
            if (!notification.isRead()) {
                newNotifications.add(response);
            }
            
            if (notification.getCreatedAt().isAfter(today) || 
                notification.getCreatedAt().toLocalDate().equals(today.toLocalDate())) {
                todayNotifications.add(response);
            } else {
                olderNotifications.add(response);
            }
        }
        
        // Limit older notifications
        if (olderNotifications.size() > limit) {
            olderNotifications = olderNotifications.subList(0, limit);
        }
        
        long unreadCount = notificationRepository.countByUserIdAndIsReadFalse(userId);
        
        return NotificationGroupResponse.builder()
                .newNotifications(newNotifications)
                .todayNotifications(todayNotifications)
                .olderNotifications(olderNotifications)
                .unreadCount(unreadCount)
                .totalCount(allNotifications.size())
                .build();
    }

    /**
     * Build NotificationResponse from Notification entity
     */
    private NotificationResponse buildNotificationResponse(Notification notification) {
        String category = determineCategory(notification);
        String timeAgo = formatTimeAgo(notification.getCreatedAt());
        
        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .campusId(notification.getCampusId())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .userPhotoUrl(notification.getUserPhotoUrl())
                .userName(extractUserNameFromMessage(notification.getMessage()))
                .relatedEntityId(notification.getRelatedEntityId())
                .isRead(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .timeAgo(timeAgo)
                .category(category)
                .build();
    }

    /**
     * Determine notification category (new, today, older)
     */
    private String determineCategory(Notification notification) {
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        
        if (!notification.isRead()) {
            return "new";
        } else if (notification.getCreatedAt().isAfter(today) || 
                   notification.getCreatedAt().toLocalDate().equals(today.toLocalDate())) {
            return "today";
        } else {
            return "older";
        }
    }

    /**
     * Format time ago (e.g., "4h", "2d", "1w")
     */
    private String formatTimeAgo(LocalDateTime createdAt) {
        if (createdAt == null) {
            return "";
        }
        
        Duration duration = Duration.between(createdAt, LocalDateTime.now());
        long minutes = duration.toMinutes();
        long hours = duration.toHours();
        long days = duration.toDays();
        
        if (minutes < 60) {
            return minutes + "m";
        } else if (hours < 24) {
            return hours + "h";
        } else if (days < 7) {
            return days + "d";
        } else if (days < 30) {
            return (days / 7) + "w";
        } else if (days < 365) {
            return (days / 30) + "mo";
        } else {
            return (days / 365) + "y";
        }
    }

    /**
     * Extract user name from notification message
     * Example: "John Doe has just posted a comment" -> "John Doe"
     */
    private String extractUserNameFromMessage(String message) {
        if (message == null || message.isEmpty()) {
            return null;
        }
        
        // Try to extract name from common patterns
        // Pattern: "[Name] has just posted..."
        if (message.contains(" has just posted")) {
            return message.substring(0, message.indexOf(" has just posted"));
        }
        // Pattern: "[Name] has posted..."
        if (message.contains(" has posted")) {
            return message.substring(0, message.indexOf(" has posted"));
        }
        // Pattern: "[Name] liked..."
        if (message.contains(" liked")) {
            return message.substring(0, message.indexOf(" liked"));
        }
        // Pattern: "[Name] registered..."
        if (message.contains(" registered")) {
            return message.substring(0, message.indexOf(" registered"));
        }
        
        return null;
    }

    @Transactional
    public Notification markAsRead(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        notification.setRead(true);
        Notification updated = notificationRepository.save(notification);
        log.info("Notification marked as read: {}", notificationId);
        return updated;
    }

    @Transactional
    public void markAllAsRead(String userId) {
        List<Notification> unreadNotifications = notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        
        for (Notification notification : unreadNotifications) {
            notification.setRead(true);
        }
        
        notificationRepository.saveAll(unreadNotifications);
        log.info("All notifications marked as read for user: {}", userId);
    }

    public long getUnreadCount(String userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    /**
     * Get notifications as NotificationResponse list
     */
    public List<NotificationResponse> getNotificationsAsResponse(String userId, int limit) {
        List<Notification> notifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
        
        if (limit > 0 && notifications.size() > limit) {
            notifications = notifications.subList(0, limit);
        }
        
        return notifications.stream()
                .map(this::buildNotificationResponse)
                .collect(Collectors.toList());
    }
}

