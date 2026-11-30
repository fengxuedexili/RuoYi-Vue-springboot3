<template>
  <div class="login-container">
    <div class="login-box">
      <h2>客户登录</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="username">用户名</label>
          <input type="text" id="username" v-model="loginForm.username" required />
        </div>
        <div class="form-group">
          <label for="password">密码</label>
          <input type="password" id="password" v-model="loginForm.password" required />
        </div>
        <div class="form-group">
          <button type="submit" class="login-button">登录</button>
        </div>
      </form>
      <div class="error-message" v-if="errorMessage">{{ errorMessage }}</div>
      <div class="register-link">
        没有账号？<a href="/register">立即注册</a>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'LoginView',
  data() {
    return {
      loginForm: {
        username: '',
        password: ''
      },
      errorMessage: ''
    }
  },
  methods: {
    async handleLogin() {
      try {
        const response = await this.$axios.post('/vatti/login', this.loginForm)
        if (response.data.code === 200) {
          // 登录成功，保存token和用户名
          localStorage.setItem('token', response.data.token)
          localStorage.setItem('username', this.loginForm.username)
          // 跳转到首页或其他页面
          this.$router.push('/')
        } else {
          this.errorMessage = response.data.msg
        }
      } catch (error) {
        this.errorMessage = '登录失败，请稍后重试'
        console.error('登录错误:', error)
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.login-box {
  width: 400px;
  padding: 40px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.login-box h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  color: #666;
}

.form-group input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
}

.login-button {
  width: 100%;
  padding: 12px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
}

.login-button:hover {
  background-color: #66b1ff;
}

.error-message {
  margin-top: 15px;
  color: #f56c6c;
  text-align: center;
}

.register-link {
  margin-top: 20px;
  text-align: center;
  color: #666;
}

.register-link a {
  color: #409eff;
  text-decoration: none;
}

.register-link a:hover {
  text-decoration: underline;
}
</style>
