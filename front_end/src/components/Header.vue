<!-- src/components/Header.vue -->
<template>
  <header class="header">
    <div class="logo">
      <img src="@/assets/logo.svg" alt="Logo" />
      <h1>项目管理系统</h1>
    </div>

    <div class="user-menu">
      <div class="notifications">
        <i class="fas fa-bell"></i>
        <span v-if="unreadNotifications > 0" class="notification-badge">
          {{ unreadNotifications }}
        </span>
      </div>

      <div class="user-dropdown" @click="toggleDropdown">
        <div class="user-info">
          <span>{{ user.username }}</span>
          <i class="fas fa-chevron-down"></i>
        </div>

        <div class="dropdown-menu" v-show="showDropdown">
          <router-link to="/profile">Profile</router-link>
          <a href="#" @click.prevent="logout">Logout</a>
        </div>
      </div>
    </div>
  </header>
</template>

<script>
import { mapGetters, mapActions } from 'vuex';

export default {
  name: 'Header',
  data() {
    return {
      showDropdown: false,
      unreadNotifications: 0
    };
  },
  computed: {
    ...mapGetters('auth', ['currentUser']),
    user() {
      return this.currentUser || {};
    }
  },
  methods: {
    ...mapActions('auth', ['logout']),
    toggleDropdown() {
      this.showDropdown = !this.showDropdown;
    },
    async handleLogout() {
      await this.logout();
      this.$router.push('/login');
    }
  },
  created() {
    // 这里可以添加获取未读通知数量的逻辑
  },
  mounted() {
    // 点击外部关闭下拉菜单
    document.addEventListener('click', (e) => {
      if (!this.$el.contains(e.target)) {
        this.showDropdown = false;
      }
    });
  },
  beforeDestroy() {
    document.removeEventListener('click', this.closeDropdown);
  }
};
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  padding: 0 20px;
  background-color: #4caf50;
  color: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.logo {
  display: flex;
  align-items: center;
}

.logo img {
  height: 40px;
  margin-right: 10px;
}

.logo h1 {
  font-size: 18px;
  font-weight: 500;
}

.user-menu {
  display: flex;
  align-items: center;
}

.notifications {
  position: relative;
  margin-right: 20px;
  cursor: pointer;
}

.notification-badge {
  position: absolute;
  top: -8px;
  right: -8px;
  background-color: #ff5252;
  color: white;
  border-radius: 50%;
  padding: 2px 6px;
  font-size: 10px;
  font-weight: bold;
}

.user-dropdown {
  position: relative;
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
}

.user-info span {
  margin-right: 5px;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  width: 150px;
  background-color: white;
  border-radius: 4px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  z-index: 10;
  margin-top: 10px;
}

.dropdown-menu a {
  display: block;
  padding: 10px 15px;
  color: #333;
  text-decoration: none;
}

.dropdown-menu a:hover {
  background-color: #f5f5f5;
}
</style>
