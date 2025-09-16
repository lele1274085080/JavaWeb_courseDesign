// src/store/modules/projects.js
import projectService from '@/services/projectService';
import {getProjectById} from "@/api/projects.js";

export default {
    namespaced: true,
    state: {
        projects: [],
        currentProject: null,
        loading: false,
        error: null,
        totalProjects: 0,
        currentPage: 1
    },
    getters: {
        allProjects: state => state.projects,
        currentProject:state =>state.currentProject,
        getProjectById: state => id => state.projects.find(p => p.id === id)
    },
    mutations: {
        SET_PROJECTS(state, projects) {
            state.projects = projects;
        },
        SET_CURRENT_PROJECT(state, project) {
            state.currentProject = project;
        },
        ADD_PROJECT(state, project) {
            state.projects.push(project);
        },
        UPDATE_PROJECT(state, updatedProject) {
            const index = state.projects.findIndex(p => p.id === updatedProject.id);
            if (index !== -1) {
                state.projects.splice(index, 1, updatedProject);
            }
        },
        REMOVE_PROJECT(state, id) {
            state.projects = state.projects.filter(p => p.id !== id);
        },
        SET_LOADING(state, status) {
            state.loading = status;
        },
        SET_ERROR(state, error) {
            state.error = error;
        },
        SET_TOTAL_PROJECTS(state, total) {
            state.totalProjects = total;
        },
        SET_CURRENT_PAGE(state, page) {
            state.currentPage = page;
        }
    },
    actions: {
        async fetchProjects({ commit }, { page = 1, size = 10 } = {}) {
            commit('SET_LOADING', true);
            try {
                const response = await projectService.getProjects({ page, size });

                // 处理后端返回的格式 {total: number, projects: array}
                if (response.data && response.data.projects) {
                    commit('SET_PROJECTS', response.data.projects);
                    commit('SET_TOTAL_PROJECTS', response.data.total);
                    commit('SET_CURRENT_PAGE', page);
                    return response.data.projects;
                } else {
                    throw new Error('Invalid API response format');
                }
            } catch (error) {
                commit('SET_ERROR', error.message);
                commit('SET_PROJECTS', []);
                console.error('Error fetching projects:', error);
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },


        async fetchProject({ commit }, id) {
            commit('SET_LOADING', true);
            try {
                const response = await projectService.getProject(id);
                // 确保response.data不为null且是有效对象
                if (response.data && typeof response.data === 'object' && response.data.id) {
                    commit('SET_CURRENT_PROJECT', response.data);
                    return response.data;
                } else {
                    commit('SET_ERROR', 'Invalid project data received');
                    commit('SET_CURRENT_PROJECT', null);
                    return null;
                }
            } catch (error) {
                commit('SET_ERROR', error.message);
                commit('SET_CURRENT_PROJECT', null);
                console.error('Error fetching project:', error);
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        async fetchProjectsByTeam({ commit }, teamId) {
            commit('SET_LOADING', true);
            commit('SET_ERROR', null);

            try {
                const response = await projectService.getProjectsByTeam(teamId);
                return response.data;
            } catch (error) {
                commit('SET_ERROR', error.message || 'Failed to fetch team projects');
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        async createProject({ commit }, project) {
            commit('SET_LOADING', true);
            try {
                const response = await projectService.createProject(project);
                if (response.data && typeof response.data === 'object') {
                    commit('ADD_PROJECT', response.data);
                    return response.data;
                } else {
                    throw new Error('Invalid response data');
                }
            } catch (error) {
                commit('SET_ERROR', error.message);
                console.error('Error creating project:', error);
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        async updateProject({ commit }, { id, project }) {
            commit('SET_LOADING', true);
            try {
                const response = await projectService.updateProject(id, project);
                if (response.data && typeof response.data === 'object') {
                    commit('UPDATE_PROJECT', response.data);
                    return response.data;
                } else {
                    throw new Error('Invalid response data');
                }
            } catch (error) {
                commit('SET_ERROR', error.message);
                console.error('Error updating project:', error);
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        async deleteProject({ commit }, id) {
            commit('SET_LOADING', true);
            try {
                await projectService.deleteProject(id);
                commit('REMOVE_PROJECT', id);
                return true;
            } catch (error) {
                commit('SET_ERROR', error.message);
                console.error('Error deleting project:', error);
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        }
    }
};
