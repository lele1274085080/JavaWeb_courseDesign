// src/main/java/org/example/projectmanager_system/service/impl/NotificationServiceImpl.java
package com.example.projectmanager_system.service.impl;

import com.example.projectmanager_system.mapper.NotificationMapper;
import com.example.projectmanager_system.entity.Notification;
import com.example.projectmanager_system.service.interfaces.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public Notification getNotificationById(Integer id) {
        return notificationMapper.findById(id);
    }

    @Override
    public List<Notification> getNotificationsByReceiverId(Integer receiverId) {
        return notificationMapper.findByReceiverId(receiverId);
    }

    @Override
    public List<Notification> getUnreadNotifications(Integer receiverId) {
        return notificationMapper.findUnreadByReceiverId(receiverId);
    }

    @Override
    public boolean addNotification(Notification notification) {
        notification.setIsRead(false);
        notification.setCreateTime(new Date());
        return notificationMapper.insert(notification) > 0;
    }

    @Override
    public boolean markAsRead(Integer id) {
        return notificationMapper.markAsRead(id) > 0;
    }

    @Override
    public boolean markAllAsRead(Integer receiverId) {
        return notificationMapper.markAllAsRead(receiverId) > 0;
    }

    @Override
    public boolean deleteNotification(Integer id) {
        return notificationMapper.deleteById(id) > 0;
    }
}
