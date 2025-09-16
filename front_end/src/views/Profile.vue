<!-- Profile.vue -->
<template>
  <div class="profile-container">
    <div class="profile-header">
      <h1>个人资料</h1>
    </div>

    <div class="profile-content" v-if="user">
      <div class="profile-card">
        <div class="profile-avatar">
          <img :src="userAvatar" alt="用户头像">
          <div class="upload-btn">
            <button @click="triggerFileUpload">更换头像</button>
            <input type="file" ref="fileInput" @change="uploadAvatar" accept="image/*" style="display: none">
          </div>
        </div>

        <div class="profile-info">
          <div class="info-group">
            <label>用户名</label>
            <div class="info-value">{{ user.username }}</div>
          </div>

          <div class="info-group">
            <label>邮箱</label>
            <div class="info-value">{{ user.email }}</div>
          </div>

          <div class="info-group">
            <label>电话</label>
            <div class="info-value">{{ user.phone || '未设置' }}</div>
          </div>

          <div class="info-group">
            <label>角色</label>
            <div class="info-value">{{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}</div>
          </div>

          <div class="info-group">
            <label>注册时间</label>
            <div class="info-value">{{ formatDate(user.createTime) }}</div>
          </div>
        </div>
      </div>

      <div class="edit-profile">
        <h2>编辑个人信息</h2>
        <form @submit.prevent="updateProfile">
          <div class="form-group">
            <label for="username">用户名</label>
            <input type="text" id="username" v-model="profileForm.username">
          </div>

          <div class="form-group">
            <label for="email">邮箱</label>
            <input type="email" id="email" v-model="profileForm.email">
          </div>

          <div class="form-group">
            <label for="phone">电话</label>
            <input type="tel" id="phone" v-model="profileForm.phone">
          </div>

          <div class="form-group">
            <label for="bio">个人简介</label>
            <textarea id="bio" v-model="profileForm.bio" rows="4"></textarea>
          </div>

          <div class="form-actions">
            <button type="submit" class="btn-primary">保存更改</button>
            <button type="button" class="btn-secondary" @click="resetForm">重置</button>
          </div>
        </form>
      </div>

      <div class="security-section">
        <h2>安全设置</h2>
        <form @submit.prevent="changePassword">
          <div class="form-group">
            <label for="currentPassword">当前密码</label>
            <input type="password" id="currentPassword" v-model="passwordForm.currentPassword">
          </div>

          <div class="form-group">
            <label for="newPassword">新密码</label>
            <input type="password" id="newPassword" v-model="passwordForm.newPassword">
          </div>

          <div class="form-group">
            <label for="confirmPassword">确认新密码</label>
            <input type="password" id="confirmPassword" v-model="passwordForm.confirmPassword">
          </div>

          <div class="form-actions">
            <button type="submit" class="btn-primary">修改密码</button>
          </div>
        </form>
      </div>
    </div>

    <div class="loading-spinner" v-else>
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>
  </div>
</template>

<script>
import { mapGetters, mapActions } from 'vuex';

export default {
  name: 'Profile',
  data() {
    return {
      profileForm: {
        username: '',
        email: '',
        phone: '',
        bio: ''
      },
      passwordForm: {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      userAvatar: '/default-avatar.png'
    };
  },
  computed: {
    ...mapGetters('auth', ['currentUser', 'isAuthenticated']),
    user() {
      return this.currentUser;
    }
  },
  methods: {
    ...mapActions('auth', ['updateUserProfile', 'changeUserPassword', 'uploadUserAvatar']),

    formatDate(dateString) {
      if (!dateString) return '未知';
      const date = new Date(dateString);
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
      });
    },

    triggerFileUpload() {
      this.$refs.fileInput.click();
    },

    async uploadAvatar(event) {
      const file = event.target.files[0];
      if (!file) return;

      // 创建预览
      const reader = new FileReader();
      reader.onload = (e) => {
        this.userAvatar = e.target.result;
      };
      reader.readAsDataURL(file);

      // 上传逻辑
      try {
        const formData = new FormData();
        formData.append('avatar', file);
        // 调用上传API
        await this.uploadUserAvatar(formData);
        this.$toast.success('头像上传成功');
      } catch (error) {
        this.$toast.error('头像上传失败: ' + (error.message || '未知错误'));
        console.error('上传头像失败:', error);
      }
    },

    async updateProfile() {
      // 简单的表单验证
      if (!this.profileForm.email) {
        this.$toast.error('邮箱不能为空');
        return;
      }

      try {
        // 确保只传递需要更新的字段，避免覆盖其他字段
        const profileData = {
          username: this.profileForm.username,
          email: this.profileForm.email,
          phone: this.profileForm.phone,
          bio: this.profileForm.bio
        };

        await this.updateUserProfile(profileData);
        this.$toast.success('个人信息更新成功');
      } catch (error) {
        this.$toast.error('更新失败: ' + (error.message || '未知错误'));
      }
    },

    async changePassword() {
      if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
        this.$toast.error('两次输入的密码不一致');
        return;
      }

      if (!this.passwordForm.currentPassword || !this.passwordForm.newPassword) {
        this.$toast.error('请输入当前密码和新密码');
        return;
      }

      try {
        // 不需要传递userId，在action中会从state获取
        await this.changeUserPassword({
          currentPassword: this.passwordForm.currentPassword,
          newPassword: this.passwordForm.newPassword
        });

        this.$toast.success('密码修改成功');
        this.passwordForm = {
          currentPassword: '',
          newPassword: '',
          confirmPassword: ''
        };
      } catch (error) {
        this.$toast.error('密码修改失败: ' + (error.message || '未知错误'));
      }
    },


    resetForm() {
      this.profileForm = {
        username: this.currentUser.username || '',
        email: this.currentUser.email || '',
        phone: this.currentUser.phone || '',
        bio: this.currentUser.bio || ''
      };
    },

    initializeForm() {
      if (this.currentUser) {
        this.resetForm();
        this.userAvatar = this.currentUser.avatar || '/default-avatar.png';
      }
    }
  },
  created() {
    if (!this.isAuthenticated) {
      this.$router.push('/login');
    } else {
      this.initializeForm();
    }
  },
  watch: {
    currentUser() {
      this.initializeForm();
    }
  }
};
</script>

<style scoped>
.profile-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.profile-header {
  margin-bottom: 30px;
  border-bottom: 1px solid #eee;
  padding-bottom: 15px;
}

.profile-header h1 {
  font-size: 24px;
  color: #333;
}

.profile-content {
  display: grid;
  grid-template-columns: 1fr;
  gap: 30px;
}

@media (min-width: 768px) {
  .profile-content {
    grid-template-columns: 1fr 1fr;
  }

  .profile-card {
    grid-column: 1 / 3;
  }
}

.profile-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

@media (min-width: 576px) {
  .profile-card {
    flex-direction: row;
  }
}

.profile-avatar {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}

@media (min-width: 576px) {
  .profile-avatar {
    margin-right: 30px;
    margin-bottom: 0;
  }
}

.profile-avatar img {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #f0f0f0;
}

.upload-btn {
  margin-top: 10px;
}

.upload-btn button {
  background: #f0f0f0;
  border: none;
  padding: 8px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.3s;
}

.upload-btn button:hover {
  background: #e0e0e0;
}

.profile-info {
  flex: 1;
}

.info-group {
  margin-bottom: 15px;
}

.info-group label {
  display: block;
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.info-value {
  font-size: 16px;
  color: #333;
  font-weight: 500;
}

.edit-profile,
.security-section {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.1);
  padding: 20px;
}

h2 {
  font-size: 18px;
  margin-bottom: 20px;
  color: #333;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-size: 14px;
  color: #555;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.form-group textarea {
  resize: vertical;
}

.form-actions {
  display: flex;
  justify-content: flex-start;
  gap: 10px;
  margin-top: 20px;
}

.btn-primary {
  background: #4a6cf7;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
}

.btn-secondary {
  background: #f0f0f0;
  color: #333;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
}

.loading-spinner {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
}

.spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border-left-color: #4a6cf7;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}
</style>
