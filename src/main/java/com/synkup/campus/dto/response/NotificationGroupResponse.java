package com.synkup.campus.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Grouped Notifications Response - Categorized by New, Today, Older
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationGroupResponse {
    private List<NotificationResponse> newNotifications; // Unread notifications
    
    private List<NotificationResponse> todayNotifications; // Today's notifications (read + unread)
    
    private List<NotificationResponse> olderNotifications; // Older notifications
    
    private long unreadCount;
    
    private long totalCount;
}

