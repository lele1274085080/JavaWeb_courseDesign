// src/api/notification.js
import api from './index';

export const getNotificationsByReceiverId = (receiverId) => {
    return api.get(`/api/notifications/receiver/${receiverId}`);
};

export const getUnreadNotifications = (receiverId) => {
    return api.get(`/api/notifications/unread/${receiverId}`);
};

export const markNotificationAsRead = (id) => {
    return api.put(`/api/notifications/${id}/read`);
};

export const markAllNotificationsAsRead = (receiverId) => {
    return api.put(`/api/notifications/read-all/${receiverId}`);
};

export const deleteNotification = (id) => {
    return api.delete(`/api/notifications/${id}`);
};
