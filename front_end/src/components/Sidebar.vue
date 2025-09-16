<!-- src/components/Sidebar.vue -->
<template>
  <aside class="sidebar">
    <nav class="sidebar-nav">
      <router-link to="/dashboard" class="nav-item">
        <i class="fas fa-tachometer-alt"></i>
        <span>主页</span>
      </router-link>

      <router-link to="/projects" class="nav-item">
        <i class="fas fa-project-diagram"></i>
        <span>项目</span>
      </router-link>

      <router-link to="/tasks" class="nav-item">
        <i class="fas fa-tasks"></i>
        <span>我的任务</span>
      </router-link>

      <router-link to="/teams" class="nav-item">
        <i class="fas fa-users"></i>
        <span>团队</span>
      </router-link>

<!--      <router-link v-if="isAdmin" to="/admin" class="nav-item">-->
<!--        <i class="fas fa-cog"></i>-->
<!--        <span>Admin</span>-->
<!--      </router-link>-->
    </nav>

    <div class="sidebar-footer">
      <router-link to="/projects/new" class="create-btn">
        <i class="fas fa-plus"></i>
        <span>新建项目</span>
      </router-link>
    </div>
  </aside>
</template>

<script>
import { mapGetters } from 'vuex';

export default {
  name: 'Sidebar',
  computed: {
    ...mapGetters('auth', ['isAdmin'])
  }
};
</script>

<style scoped>
.sidebar {
  width: 250px;
  background-color: #2c3e50;
  color: white;
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px);
}

.sidebar-nav {
  flex: 1;
  padding: 20px 0;
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  transition: all 0.3s;
}

.nav-item i {
  margin-right: 10px;
  width: 20px;
  text-align: center;
}

.nav-item:hover, .router-link-active {
  background-color: rgba(255, 255, 255, 0.1);
  color: white;
}

.sidebar-footer {
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.create-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #4caf50;
  color: white;
  padding: 10px;
  border-radius: 4px;
  text-decoration: none;
  transition: background-color 0.3s;
}

.create-btn i {
  margin-right: 8px;
}

.create-btn:hover {
  background-color: #43a047;
}
</style>
