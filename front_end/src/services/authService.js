// src/services/authService.js
import api from './api';

export default {
    login(credentials) {
        return api.post('/api/users/login', credentials);
    },

    register(userData) {
        return api.post('/api/users/register', userData);
    },

    logout() {
        localStorage.removeItem('token');
        return Promise.resolve();
        // 如果需要后端注销: return api.post('/auth/logout');
    },

    getCurrentUser() {
        return api.get('/api/user/current');
    },

    // 添加修改个人资料的方法
    updateProfile(userData) {
        return api.put(`/api/users/${userData.id}`, userData);
    },

    // 添加修改密码的方法
    changePassword(userData) {
        return api.put(`/api/users/${userData.id}`, {
            id: userData.id,
            password: userData.newPassword
        });
    },
    // 添加上传头像的方法
    uploadAvatar(formData) {
        return api.post('/api/users/avatar', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });
    }
};
