// src/services/teamService.js
import axios from 'axios';

// 从localStorage获取token
const getAuthToken = () => {
    return localStorage.getItem('token');
};

// 创建一个配置了基本设置的axios实例
const apiClient = axios.create({
    baseURL: '/api',
    headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json'
    }
});

// 添加请求拦截器来设置认证头
apiClient.interceptors.request.use(
    config => {
        const token = getAuthToken();
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`;
        }
        return config;
    },
    error => Promise.reject(error)
);

function handleError(error) {
    console.error('API错误:', error);
    if (error.response) {
        return Promise.reject(new Error(error.response.data.message || '服务器错误'));
    }
    return Promise.reject(error);
}

export const getTeamByProject = async (projectId) => {
    try {
        const response = await axios.get(`/api/projects/${projectId}/team`);
        return response.data;
    } catch (error) {
        return handleError(error);
    }
};

export default {
    getTeams({ page = 1, size = 10 } = {}) {
        return apiClient.get('/teams', {
            params: { page, size }
        });
    },

    getTeamById(id) {
        return apiClient.get(`/teams/${id}`);
    },

    createTeam(team) {
        return apiClient.post('/teams', team);
    },

    updateTeam(id, team) {
        return apiClient.put(`/teams/${id}`, team);
    },

    deleteTeam(id) {
        return apiClient.delete(`/teams/${id}`);
    },

    getTeamMembers(teamId) {
        return apiClient.get(`/teams/${teamId}/members`);
    },

    addTeamMember(teamId, userId) {
        return apiClient.post(`/teams/${teamId}/members`, { userId });
    },

    removeTeamMember(teamId, userId) {
        return apiClient.delete(`/teams/${teamId}/members/${userId}`);
    },
    getTeamByProject(projectId) {
        return axios.get(`/api/projects/${projectId}/team`)
            .catch(handleError);
    }
};
