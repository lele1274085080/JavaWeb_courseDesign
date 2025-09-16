import api from '@/api/index'; // 假设与 projects.js 相同的 API 客户端

const state = {
    files: [],
    loading: false,
    error: null,
};

const getters = {
    allFiles: (state) => state.files,
    isLoading: (state) => state.loading,
    error: (state) => state.error,
};

const actions = {
    async fetchProjectFiles({ commit }, projectId) {
        commit('setLoading', true);
        commit('clearError');
        try {
            const response = await api.get(`/api/files/project/${projectId}`);
            commit('setFiles', Array.isArray(response.data) ? response.data : []);
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to fetch files');
            commit('setFiles', []);
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async uploadProjectFile({ commit }, { file, projectId }) {
        commit('setLoading', true);
        commit('clearError');
        try {
            const formData = new FormData();
            formData.append('file', file);
            formData.append('projectId', projectId);
            const response = await api.post('/api/files/upload', formData, {
                headers: { 'Content-Type': 'multipart/form-data' },
            });
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to upload file');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async downloadFile({ commit }, fileId) {
        commit('setLoading', true);
        commit('clearError');
        try {
            const response = await api.get(`/api/files/${fileId}/download`, {
                responseType: 'blob',
            });
            const url = window.URL.createObjectURL(new Blob([response.data]));
            const link = document.createElement('a');
            link.href = url;
            link.setAttribute('download', `file-${fileId}`);
            document.body.appendChild(link);
            link.click();
            document.body.removeChild(link);
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to download file');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async deleteProjectFile({ commit }, fileId) {
        commit('setLoading', true);
        commit('clearError');
        try {
            await api.delete(`/api/files/${fileId}`);
            commit('removeFile', fileId);
            return true;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to delete file');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },
};

const mutations = {
    setFiles(state, files) {
        state.files = Array.isArray(files) ? files : [];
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
    removeFile(state, fileId) {
        state.files = state.files.filter((file) => file.id !== fileId);
    },
};

export default {
    namespaced: true,
    state,
    getters,
    actions,
    mutations,
};
