// src/store/modules/teams.js
import teamService from '@/services/teamService';

export default {
    namespaced: true,
    state: {
        teams: [],
        loading: false,
        error: null,
        totalTeams: 0,
        currentPage: 1,
        currentTeam: null,  // 添加这一行
        teamMembers: []     // 添加这一行
    },
    getters: {
        allTeams: state => state.teams,
        currentTeam: state => state.currentTeam,
        teamMembers: state => state.teamMembers
    },
    mutations: {
        SET_TEAMS(state, teams) {
            state.teams = teams;
        },
        SET_LOADING(state, status) {
            state.loading = status;
        },
        SET_ERROR(state, error) {
            state.error = error;
        },
        SET_TOTAL_TEAMS(state, total) {
            state.totalTeams = total;
        },
        SET_CURRENT_PAGE(state, page) {
            state.currentPage = page;
        },
        SET_CURRENT_TEAM(state, team) {  // 添加这个mutation
            state.currentTeam = team;
        },
        SET_TEAM_MEMBERS(state, members) {
            state.teamMembers = members;
        }
    },
    actions: {
        async fetchTeamById({ commit }, id) {
            commit('SET_LOADING', true);
            commit('SET_ERROR', null);

            try {
                const response = await teamService.getTeamById(id);
                commit('SET_CURRENT_TEAM', response.data);
                return response.data;
            } catch (error) {
                commit('SET_ERROR', error.message || 'Failed to fetch team');
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        async fetchTeamByProject({ commit }, projectId) {
            commit('SET_LOADING', true);
            console.log('Vuex: 开始获取项目团队，项目ID:', projectId);

            try {
                const response = await teamService.getTeamByProject(projectId);
                console.log('Vuex: API 响应:', response);
                return response.data;
            } catch (error) {
                console.error('Vuex: 获取项目团队失败:', error);
                return null;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        async fetchTeamMembers({ commit }, teamId) {
            commit('SET_LOADING', true);
            commit('SET_ERROR', null);

            try {
                const response = await teamService.getTeamMembers(teamId);
                commit('SET_TEAM_MEMBERS', response.data);
                return response.data;
            } catch (error) {
                commit('SET_ERROR', error.message || 'Failed to fetch team members');
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },
        async fetchTeams({ commit }, { page = 1, size = 10 } = {}) {
            commit('SET_LOADING', true);
            commit('SET_ERROR', null);

            try {
                const response = await teamService.getTeams({ page, size });
                commit('SET_TEAMS', response.data.teams || response.data);
                commit('SET_TOTAL_TEAMS', response.data.total || response.data.length);
                commit('SET_CURRENT_PAGE', page);
                return response.data;
            } catch (error) {
                commit('SET_ERROR', error.message || 'Failed to fetch teams');
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        async createTeam({ commit, dispatch }, team) {
            commit('SET_LOADING', true);
            commit('SET_ERROR', null);

            try {
                const response = await teamService.createTeam(team);
                dispatch('fetchTeams');
                return response.data;
            } catch (error) {
                commit('SET_ERROR', error.message || 'Failed to create team');
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        async updateTeam({ commit, dispatch }, { id, team }) {
            commit('SET_LOADING', true);
            commit('SET_ERROR', null);

            try {
                const response = await teamService.updateTeam(id, team);
                dispatch('fetchTeams');
                return response.data;
            } catch (error) {
                commit('SET_ERROR', error.message || 'Failed to update team');
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        async deleteTeam({ commit, dispatch }, id) {
            commit('SET_LOADING', true);
            commit('SET_ERROR', null);

            try {
                await teamService.deleteTeam(id);
                dispatch('fetchTeams');
            } catch (error) {
                commit('SET_ERROR', error.message || 'Failed to delete team');
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        }
    }
};
