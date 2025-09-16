// src/api/tasks.js
import api from './index';

export const getTaskById = (id) => {
    return api.get(`/api/tasks/${id}`);
};

export const getTasksByProjectId = (projectId) => {
    return api.get(`/api/tasks/project/${projectId}`);
};

export const getTasksByAssigneeId = (assigneeId) => {
    return api.get(`/api/tasks/assignee/${assigneeId}`);
};

export const getAllTasks = (page = 1, size = 10) => {
    return api.get(`/api/tasks?page=${page}&size=${size}`);
};

export const createTask = (task) => {
    return api.post(`/api/tasks`, task);
};

export const updateTask = (id, task) => {
    return api.put(`/api/tasks/${id}`, task);
};

export const deleteTask = (id) => {
    return api.delete(`/api/tasks/${id}`);
};
