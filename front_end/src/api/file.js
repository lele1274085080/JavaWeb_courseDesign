// src/api/files.js
import api from './index';

export const getFilesByProjectId = (projectId) => {
    return api.get(`/api/files/project/${projectId}`);
};

export const uploadFile = (file, projectId) => {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('projectId', projectId);

    return api.post('/api/files/upload', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    });
};

export const downloadFile = (fileId) => {
    return api.get(`/api/files/${fileId}/download`, {
        responseType: 'blob'
    });
};

export const deleteFile = (fileId) => {
    return api.delete(`/api/files/${fileId}`);
};
