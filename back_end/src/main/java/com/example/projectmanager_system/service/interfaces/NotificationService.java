// src/main/java/org/example/projectmanager_system/service/interfaces/NotificationService.java
package com.example.projectmanager_system.service.interfaces;

import com.example.projectmanager_system.entity.Notification;

import java.util.List;

public interface NotificationService {
    Notification getNotificationById(Integer id);
    List<Notification> getNotificationsByReceiverId(Integer receiverId);
    List<Notification> getUnreadNotifications(Integer receiverId);
    boolean addNotification(Notification notification);
    boolean markAsRead(Integer id);
    boolean markAllAsRead(Integer receiverId);
    boolean deleteNotification(Integer id);
}
