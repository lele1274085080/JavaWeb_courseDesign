import { createRouter, createWebHistory } from 'vue-router';
import store from '@/store';

import Login from '@/views/Login.vue';
import Register from '@/views/Register.vue';
import Dashboard from '@/views/Dashboard.vue';
import ProjectList from '@/views/ProjectList.vue';
import ProjectDetail from '@/views/ProjectDetail.vue';
import ProjectForm from '@/components/ProjectForm.vue';
import Tasks from '@/views/Tasks.vue';
import TaskDetail from '@/views/TaskDetail.vue';
import TeamList from '@/views/TeamList.vue';
import TeamDetail from '@/views/TeamDetail.vue';
import TeamEdit from '@/views/TeamEdit.vue';
import Profile from '@/views/Profile.vue';
import NewProject from '@/views/NewProject.vue';

const routes = [
    // 认证相关路由
    {
        path: '/login',
        name: 'Login',
        component: Login,
        meta: { requiresAuth: false }
    },
    {
        path: '/register',
        name: 'Register',
        component: Register,
        meta: { requiresAuth: false }
    },

    // 主页重定向
    {
        path: '/',
        redirect: '/dashboard'
    },

    // 仪表盘
    {
        path: '/dashboard',
        name: 'Dashboard',
        component: Dashboard,
        meta: { requiresAuth: true }
    },

    // 项目相关路由
    {
        path: '/projects',
        name: 'ProjectList',
        component: ProjectList,
        meta: { requiresAuth: true }
    },
    {
        path: '/projects/new',
        name: 'NewProject',
        component: NewProject,
        meta: { requiresAuth: true }
    },
    {
        path: '/projects/:id',
        name: 'ProjectDetail',
        component: ProjectDetail,
        meta: { requiresAuth: true }
    },
    {
        path: '/projects/:id/edit',
        name: 'EditProject',
        component: ProjectForm,
        meta: { requiresAuth: true, isEdit: true }
    },
    {
        path: '/tasks',
        name: 'Tasks',
        component: Tasks,
        meta: { requiresAuth: true }
    },
    {
        path: '/tasks/:id',
        name: 'TaskDetail',
        component: TaskDetail,
        meta: { requiresAuth: true }
    },

    // 团队相关路由
    {
        path: '/teams',
        name: 'TeamList',
        component: TeamList,
        meta: { requiresAuth: true }
    },
    {
        path: '/teams/:id',
        name: 'TeamDetail',
        component: TeamDetail,
        meta: { requiresAuth: true }
    },
    {
        path: '/teams/new',
        name: 'TeamCreate',
        component: TeamEdit,
        meta: { requiresAuth: true }
    },
    {
        path: '/teams/:id/edit',
        name: 'TeamEdit',
        component: TeamEdit,
        meta: { requiresAuth: true }
    },

    // 用户相关路由
    {
        path: '/profile',
        name: 'Profile',
        component: Profile,
        meta: { requiresAuth: true }
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

// 导航守卫
router.beforeEach((to, from, next) => {
    const isAuthenticated = store.getters['auth/isAuthenticated'];

    if (to.meta.requiresAuth && !isAuthenticated) {
        next('/login');
    } else if (!to.meta.requiresAuth && isAuthenticated) {
        next('/dashboard');
    } else {
        next();
    }
});

export default router;
