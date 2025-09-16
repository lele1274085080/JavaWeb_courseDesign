// src/api/user.js
import api from './index';

export const login = (username, password) => {
    return api.post('/api/users/login', { username, password });
};

export const register = (user) => {
    return api.post('/api/users/register', user);
};

export const getUserById = (id) => {
    return api.get(`/api/users/${id}`);
};

export const getAllUsers = () => {
    return api.get('/api/users');
};

export const updateUser = (id, userData) => {
    return api.put(`/api/users/${id}`, userData);
};

export const deleteUser = (id) => {
    return api.delete(`/api/users/${id}`);
};
