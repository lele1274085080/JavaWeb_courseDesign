// src/store/modules/notification.js
import {
    getNotificationsByReceiverId,
    getUnreadNotifications,
    markNotificationAsRead,
    markAllNotificationsAsRead,
    deleteNotification
} from '@/api/notification';

const state = {
    notifications: [],
    unreadCount: 0,
    loading: false,
    error: null
};

const getters = {
    allNotifications: state => state.notifications,
    unreadCount: state => state.unreadCount,
    isLoading: state => state.loading,
    error: state => state.error
};

const actions = {
    async fetchNotifications({ commit }, receiverId) {
        commit('setLoading', true);
        commit('clearError');

        try {
            const response = await getNotificationsByReceiverId(receiverId);
            commit('setNotifications', response.data);
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to fetch notifications');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async fetchUnreadNotifications({ commit }, receiverId) {
        commit('setLoading', true);
        commit('clearError');

        try {
            const response = await getUnreadNotifications(receiverId);
            commit('setUnreadCount', response.data.length);
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to fetch unread notifications');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async markAsRead({ commit }, id) {
        commit('setLoading', true);
        commit('clearError');

        try {
            await markNotificationAsRead(id);
            commit('updateNotificationStatus', id);
            commit('decrementUnreadCount');
            return true;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to mark notification as read');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async markAllAsRead({ commit }, receiverId) {
        commit('setLoading', true);
        commit('clearError');

        try {
            await markAllNotificationsAsRead(receiverId);
            commit('markAllNotificationsAsRead');
            commit('resetUnreadCount');
            return true;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to mark all notifications as read');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async deleteNotification({ commit }, id) {
        commit('setLoading', true);
        commit('clearError');

        try {
            await deleteNotification(id);
            commit('removeNotification', id);
            return true;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to delete notification');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    }
};

const mutations = {
    setNotifications(state, notifications) {
        state.notifications = notifications;
        state.unreadCount = notifications.filter(n => !n.isRead).length;
    },
    setUnreadCount(state, count) {
        state.unreadCount = count;
    },
    updateNotificationStatus(state, id) {
        const notification = state.notifications.find(n => n.id === id);
        if (notification) {
            notification.isRead = true;
        }
    },
    decrementUnreadCount(state) {
        if (state.unreadCount > 0) {
            state.unreadCount--;
        }
    },
    markAllNotificationsAsRead(state) {
        state.notifications.forEach(notification => {
            notification.isRead = true;
        });
    },
    resetUnreadCount(state) {
        state.unreadCount = 0;
    },
    setLoading(state, loading) {
        state.loading = loading;
    },
    setError(state, error) {
        state.error = error;
    },
    clearError(state) {
        state.error = null;
    },
    removeNotification(state, id) {
        const notification = state.notifications.find(n => n.id === id);
        if (notification && !notification.isRead) {
            state.unreadCount--;
        }
        state.notifications = state.notifications.filter(n => n.id !== id);
    }
};

export default {
    namespaced: true,
    state,
    getters,
    actions,
    mutations
};
