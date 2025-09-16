<!-- src/views/Register.vue -->
<template>
  <div class="register-container">
    <div class="register-form">
      <h2>Create Account</h2>
      <div v-if="error" class="error-message">{{ error }}</div>

      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label for="username">Username</label>
          <input
              type="text"
              id="username"
              v-model="userData.username"
              required
          />
        </div>

        <div class="form-group">
          <label for="email">Email</label>
          <input
              type="email"
              id="email"
              v-model="userData.email"
              required
          />
        </div>

        <div class="form-group">
          <label for="password">Password</label>
          <input
              type="password"
              id="password"
              v-model="userData.password"
              required
          />
        </div>

        <div class="form-group">
          <label for="confirmPassword">Confirm Password</label>
          <input
              type="password"
              id="confirmPassword"
              v-model="confirmPassword"
              required
          />
          <div v-if="passwordMismatch" class="field-error">
            Passwords do not match
          </div>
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

        <button type="submit" :disabled="loading || passwordMismatch || !captchaValid">
          {{ loading ? 'Creating Account...' : 'Register' }}
        </button>

        <div class="login-link">
          Already have an account? <router-link to="/login">Login</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import { mapState, mapActions } from 'vuex';
import api from '@/services/api';

export default {
  name: 'Register',
  data() {
    return {
      userData: {
        username: '',
        email: '',
        password: '',
        role: 'USER'
      },
      confirmPassword: '',
      captchaInput: '',
      captchaImageUrl: '/api/captcha',
      captchaValid: false
    };
  },
  computed: {
    ...mapState('auth', ['loading', 'error']),
    passwordMismatch() {
      return this.userData.password &&
          this.confirmPassword &&
          this.userData.password !== this.confirmPassword;
    }
  },
  methods: {
    ...mapActions('auth', ['register']),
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
    async handleRegister() {
      if (this.passwordMismatch) {
        return;
      }

      if (!this.captchaValid) {
        this.$store.commit('auth/SET_ERROR', 'Please enter a valid verification code');
        return;
      }

      try {
        // 创建包含验证码的注册数据
        const registerData = {
          ...this.userData,
          captcha: this.captchaInput
        };

        await this.register(registerData);
        this.$router.push('/login');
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
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f5f5;
}

.register-form {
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

button[type="submit"] {
  width: 100%;
  padding: 12px;
  background-color: #4caf50;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  margin-top: 10px;
}

button:disabled {
  background-color: #a5d6a7;
  cursor: not-allowed;
}

.login-link {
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

.field-error {
  color: #c62828;
  font-size: 14px;
  margin-top: 5px;
}
</style>
