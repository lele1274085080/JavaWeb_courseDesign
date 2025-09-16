// src/main/java/org/example/projectmanager_system/mapper/NotificationMapper.java
package com.example.projectmanager_system.mapper;

import com.example.projectmanager_system.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface NotificationMapper {
    Notification findById(Integer id);
    List<Notification> findByReceiverId(Integer receiverId);
    List<Notification> findUnreadByReceiverId(Integer receiverId);
    int insert(Notification notification);
    int markAsRead(Integer id);
    int markAllAsRead(Integer receiverId);
    int deleteById(Integer id);
}
