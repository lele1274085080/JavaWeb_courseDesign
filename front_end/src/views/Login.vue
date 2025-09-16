<!-- src/views/Login.vue -->
<template>
  <div class="login-container">
    <div class="login-form">
      <h2>Log In</h2>
      <div v-if="error" class="error-message">{{ error }}</div>

      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="username">Username</label>
          <input
              type="text"
              id="username"
              v-model="credentials.username"
              required
          />
        </div>

        <div class="form-group">
          <label for="password">Password</label>
          <input
              type="password"
              id="password"
              v-model="credentials.password"
              required
          />
        </div>

        <div class="form-group captcha-group">
          <label for="captcha">Verification Code</label>
          <div class="captcha-container">
            <input
                type="text"
                id="captcha"
                v-model="captchaInput"
                required
                placeholder="Enter code"
            />
            <div class="captcha-image-container">
              <img :src="captchaImageUrl" alt="Captcha" @click="refreshCaptcha" title="Click to refresh" />
              <button type="button" class="btn-refresh" @click="refreshCaptcha">
                <i class="fas fa-sync-alt"></i> Refresh
              </button>
            </div>
          </div>
        </div>

        <div class="remember-me">
          <input type="checkbox" id="remember" v-model="credentials.remember">
          <label for="remember">Remember me</label>
        </div>

        <button type="submit" :disabled="loading || !captchaValid">
          {{ loading ? 'Logging in...' : 'Log In' }}
        </button>

        <div class="register-link">
          Don't have an account? <router-link to="/register">Register</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';
import api from '@/services/api';

export default {
  name: 'Login',
  data() {
    return {
      credentials: {
        username: '',
        password: '',
        remember: false
      },
      captchaInput: '',
      captchaImageUrl: '/api/captcha',
      captchaValid: false
    };
  },
  computed: {
    ...mapState('auth', ['loading', 'error'])
  },
  methods: {
    ...mapActions('auth', ['login']),
    refreshCaptcha() {
      this.captchaImageUrl = `/api/captcha?timestamp=${new Date().getTime()}`;
      this.captchaInput = '';
      this.captchaValid = false;
    },
    async validateCaptcha() {
      if (!this.captchaInput) {
        this.captchaValid = false;
        return;
      }

      try {
        const response = await api.post('/api/verify-captcha', { captchaInput: this.captchaInput });

        this.captchaValid = response.data.success;
      } catch (error) {
        this.captchaValid = false;
        console.error('Error validating captcha:', error);
      }
    },
    async handleLogin() {
      if (!this.captchaValid) {
        this.$store.commit('auth/SET_ERROR', 'Please enter a valid verification code');
        return;
      }

      try {
        // 创建包含验证码的登录数据
        const loginData = {
          ...this.credentials,
          captcha: this.captchaInput
        };

        await this.login(loginData);
        const redirectPath = this.$route.query.redirect || '/dashboard';
        this.$router.push(redirectPath);
      } catch (error) {
        // 错误会在store中处理
      }
    }
  },
  watch: {
    captchaInput() {
      this.validateCaptcha();
    }
  },
  mounted() {
    this.refreshCaptcha();
  }
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f5f5;
}

.login-form {
  width: 400px;
  padding: 30px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

h2 {
  text-align: center;
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 15px;
}

label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
}

input[type="text"],
input[type="password"],
input[type="email"] {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
}

.captcha-group {
  margin-bottom: 20px;
}

.captcha-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.captcha-image-container {
  display: flex;
  align-items: center;
  gap: 10px;
}

.captcha-image-container img {
  height: 40px;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
}

.btn-refresh {
  background: none;
  border: 1px solid #ddd;
  border-radius: 4px;
  color: #4caf50;
  cursor: pointer;
  padding: 5px 10px;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 5px;
}

.btn-refresh:hover {
  background-color: #f5f5f5;
}

.remember-me {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.remember-me input {
  margin-right: 10px;
}

button[type="submit"] {
  width: 100%;
  padding: 12px;
  background-color: #4caf50;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
}

button:disabled {
  background-color: #a5d6a7;
  cursor: not-allowed;
}

.register-link {
  text-align: center;
  margin-top: 20px;
}

.error-message {
  background-color: #ffebee;
  color: #c62828;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 15px;
}
</style>
