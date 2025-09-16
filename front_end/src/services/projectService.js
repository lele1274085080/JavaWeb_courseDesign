// src/services/projectService.js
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

// 添加响应拦截器
apiClient.interceptors.response.use(
    response => {
        // 检查响应类型
        const contentType = response.headers['content-type'];
        if (contentType && contentType.includes('text/html')) {
            return Promise.reject(new Error('Received HTML instead of JSON'));
        }
        return response;
    },
    error => {
        if (error.response) {
            console.error('API Error:', error.response.status, error.response.data);

            // 如果是401错误，可能需要重定向到登录页面
            if (error.response.status === 401) {
                console.log('Authentication required. Redirecting to login...');
                // 如果需要，可以在这里添加重定向到登录页面的逻辑
                // window.location.href = '/login';
            }

            return Promise.reject(error);
        } else if (error.request) {
            console.error('No response received:', error.request);
            return Promise.reject(new Error('No response from server'));
        } else {
            console.error('Request error:', error.message);
            return Promise.reject(error);
        }
    }
);

export default {
    getProjects({ page = 1, size = 10 } = {}) {
        return apiClient.get('/projects', {
            params: { page, size }
        });
    },

    getProject(id) {
        return apiClient.get(`/projects/${id}`);
    },

    getProjectsByTeam(teamId) {
        return apiClient.get(`/teams/${teamId}/projects`);
    },

    createProject(project) {
        console.log('Creating project with data:', project);
        return apiClient.post('/projects', project);
    },

    updateProject(id, project) {
        return apiClient.put(`/projects/${id}`, project);
    },

    deleteProject(id) {
        return apiClient.delete(`/projects/${id}`);
    }
};
