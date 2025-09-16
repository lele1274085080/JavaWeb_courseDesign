//src/store/modules/tasks.js

import {
    getTaskById,
    getTasksByProjectId,
    getTasksByAssigneeId,
    getAllTasks,
    createTask,
    updateTask,
    deleteTask,
} from '@/api/tasks.js';

const state = {
    tasks: [],
    currentTask: null,
    loading: false,
    error: null,
    totalTasks: 0,
    currentPage: 1,
};

const getters = {
    allTasks: (state) => state.tasks,
    currentTask: (state) => state.currentTask,
    isLoading: (state) => state.loading,
    error: (state) => state.error,
    totalTasks: (state) => state.totalTasks,
};

const actions = {
    async fetchTasks({ commit }, { page = 1, size = 10 } = {}) {
        commit('setLoading', true);
        commit('clearError');
        try {
            const response = await getAllTasks(page, size);
            commit('setTasks', response.data.tasks);
            commit('setTotalTasks', response.data.total);
            commit('setCurrentPage', page);
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to fetch tasks');
            commit('setTasks', []);
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async fetchTaskById({ commit }, id) {
        commit('setLoading', true);
        commit('clearError');
        try {
            const response = await getTaskById(id);
            commit('setCurrentTask', response.data);
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to fetch task');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async fetchTasksByProject({ commit }, projectId) {
        commit('setLoading', true);
        commit('clearError');
        try {
            const response = await getTasksByProjectId(projectId);
            commit('setTasks', Array.isArray(response.data) ? response.data : []);
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to fetch tasks');
            commit('setTasks', []);
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async fetchTasksByAssignee({ commit }, assigneeId) {
        commit('setLoading', true);
        commit('clearError');
        try {
            const response = await getTasksByAssigneeId(assigneeId);
            commit('setTasks', Array.isArray(response.data) ? response.data : []);
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to fetch tasks');
            commit('setTasks', []);
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async createTask({ commit }, task) {
        commit('setLoading', true);
        commit('clearError');
        try {
            const response = await createTask(task);
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to create task');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async updateTask({ commit }, { id, task }) {
        commit('setLoading', true);
        commit('clearError');
        try {
            const response = await updateTask(id, task);
            return response.data;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to update task');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },

    async deleteTask({ commit }, id) {
        commit('setLoading', true);
        commit('clearError');
        try {
            await deleteTask(id);
            commit('removeTask', id);
            return true;
        } catch (error) {
            commit('setError', error.response?.data || 'Failed to delete task');
            throw error;
        } finally {
            commit('setLoading', false);
        }
    },
};

const mutations = {
    setTasks(state, tasks) {
        state.tasks = Array.isArray(tasks) ? tasks : [];
    },
    setCurrentTask(state, task) {
        state.currentTask = task;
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
    removeTask(state, id) {
        state.tasks = state.tasks.filter((task) => task.id !== id);
    },
    setTotalTasks(state, total) {
        state.totalTasks = total;
    },
    setCurrentPage(state, page) {
        state.currentPage = page;
    },
};

export default {
    namespaced: true,
    state,
    getters,
    actions,
    mutations,
};
