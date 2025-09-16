// src/store/modules/auth.js
import {login, register} from '@/api/user';
import authService from '@/services/authService';

export default {
    namespaced: true,
    state: {
        token: localStorage.getItem('token') || null,
        user: JSON.parse(localStorage.getItem('user')) || null,
        loading: false,
        error: null
    },
    getters: {
        isAuthenticated: state => !!state.token,
        currentUser: state => state.user,
        isAdmin: state => state.user && state.user.role === 'ADMIN'
    },
    mutations: {
        SET_TOKEN(state, token) {
            state.token = token;
            if (token) {
                localStorage.setItem('token', token);
            } else {
                localStorage.removeItem('token');
            }
        },
        SET_USER(state, user) {
            state.user = user;
            if (user) {
                localStorage.setItem('user', JSON.stringify(user));
            } else {
                localStorage.removeItem('user');
            }
        },
        SET_LOADING(state, status) {
            state.loading = status;
        },
        SET_ERROR(state, error) {
            state.error = error;
        }
    },
    actions: {
        async login({ commit }, credentials) {
            commit('SET_LOADING', true);
            try {
                const response = await authService.login(credentials);
                commit('SET_TOKEN', response.data.token);
                commit('SET_USER', response.data.user);
                commit('SET_ERROR', null);
                return response.data;
            } catch (error) {
                commit('SET_ERROR', error.message);
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        async logout({ commit }) {
            try {
                await authService.logout();
            } catch (error) {
                console.error('Logout error:', error);
            } finally {
                commit('SET_TOKEN', null);
                commit('SET_USER', null);
            }
        },

        async register({ commit }, userData) {
            commit('SET_LOADING', true);
            try {
                console.log('注册数据:', userData);
                const response = await authService.register(userData);
                commit('SET_ERROR', null);
                return response.data;
            } catch (error) {
                commit('SET_ERROR', error.message);
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        // 添加更新用户资料的action
        async updateUserProfile({ commit, state }, profileData) {
            commit('SET_LOADING', true);
            try {
                // 确保传递用户ID
                const userData = {
                    ...profileData,
                    id: state.user.id
                };

                // 调用API更新用户信息
                await authService.updateProfile(userData);

                // 更新本地状态
                const updatedUser = {
                    ...state.user,
                    ...profileData
                };
                commit('SET_USER', updatedUser);

                return { success: true };
            } catch (error) {
                commit('SET_ERROR', error.message || '更新失败');
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        // 添加修改密码的action
        async changeUserPassword({ commit, state }, passwordData) {
            commit('SET_LOADING', true);
            try {
                // 从state中获取userId
                const userId = state.user.id;
                if (!userId) {
                    throw new Error('用户未登录');
                }

                // 添加userId到密码数据中
                const userData = {
                    ...passwordData,
                    id: userId
                };

                // 调用密码修改API
                const response = await authService.changePassword(userData);

                commit('SET_ERROR', null);
                return response.data || { success: true };
            } catch (error) {
                const errorMsg = error.response?.data || error.message || '修改密码失败';
                commit('SET_ERROR', errorMsg);
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        },

        // 添加上传头像的action
        async uploadUserAvatar({ commit, state }, formData) {
            commit('SET_LOADING', true);
            try {
                const response = await authService.uploadAvatar(formData);

                // 更新用户头像
                if (response.data && response.data.avatarUrl) {
                    const updatedUser = { ...state.user, avatar: response.data.avatarUrl };
                    commit('SET_USER', updatedUser);
                }

                commit('SET_ERROR', null);
                return response.data;
            } catch (error) {
                commit('SET_ERROR', error.message);
                throw error;
            } finally {
                commit('SET_LOADING', false);
            }
        }
    }
};
