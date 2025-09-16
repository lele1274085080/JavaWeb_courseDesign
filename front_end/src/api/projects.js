// src/api/projects.js
import api from './index';

export const getProjectById = (id) => {
    return api.get(`/api/projects/${id}`);
};

export const getProjectsByCreatorId = (creatorId) => {
    return api.get(`/api/projects/creator/${creatorId}`);
};

export const getAllProjects = (page = 1, size = 10) => {
    return api.get(`/api/projects?page=${page}&size=${size}`);
};

export const createProject = (project) => {
    return api.post('/api/projects', project);
};

export const updateProject = (id, project) => {
    return api.put(`/api/projects/${id}`, project);
};

export const deleteProject = (id) => {
    return api.delete(`/api/projects/${id}`);
};
