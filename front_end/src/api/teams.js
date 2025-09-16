// src/api/teams.js
import api from './index';

export const getTeamById = (id) => {
    return api.get(`/api/teams/${id}`);
};

export const getAllTeams = () => {
    return api.get('/api/teams');
};

export const createTeam = (team) => {
    return api.post('/api/teams', team);
};

export const updateTeam = (id, team) => {
    return api.put(`/api/teams/${id}`, team);
};

export const deleteTeam = (id) => {
    return api.delete(`/api/teams/${id}`);
};

export const getTeamMembers = (teamId) => {
    return api.get(`/api/teams/${teamId}/members`);
};

export const addTeamMember = (teamId, userId, role) => {
    return api.post(`/api/teams/${teamId}/members`, { userId, role });
};

export const removeTeamMember = (teamId, userId) => {
    return api.delete(`/api/teams/${teamId}/members/${userId}`);
};
