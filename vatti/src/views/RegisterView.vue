<template>
  <div class="register-container">
    <div class="register-box">
      <h2>客户注册</h2>
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label for="username">用户名</label>
          <input type="text" id="username" v-model="registerForm.username" required />
        </div>
        <div class="form-group">
          <label for="password">密码</label>
          <input type="password" id="password" v-model="registerForm.password" required />
        </div>
        <div class="form-group">
          <label for="confirmPassword">确认密码</label>
          <input type="password" id="confirmPassword" v-model="registerForm.confirmPassword" required />
        </div>
        <div class="form-group">
          <label>验证方式</label>
          <el-radio-group v-model="registerForm.verifyType">
            <el-radio label="phone">手机验证</el-radio>
            <el-radio label="email">邮箱验证</el-radio>
          </el-radio-group>
        </div>
        <div class="form-group" v-if="registerForm.verifyType === 'phone'">
          <label for="phoneNumber">手机号码</label>
          <div style="display: flex;">
            <input type="text" id="phoneNumber" v-model="registerForm.phoneNumber" required style="flex: 1; margin-right: 10px;" />
            <el-button type="primary" @click="sendSmsCode" :disabled="smsDisabled">{{ smsText }}</el-button>
          </div>
        </div>
        <div class="form-group" v-if="registerForm.verifyType === 'phone'">
          <label for="smsCode">短信验证码</label>
          <input type="text" id="smsCode" v-model="registerForm.smsCode" required />
        </div>
        <div class="form-group" v-if="registerForm.verifyType === 'email'">
          <label for="email">邮箱</label>
          <div style="display: flex;">
            <input type="email" id="email" v-model="registerForm.email" required style="flex: 1; margin-right: 10px;" />
            <el-button type="primary" @click="sendEmailCode" :disabled="emailDisabled">{{ emailText }}</el-button>
          </div>
        </div>
        <div class="form-group" v-if="registerForm.verifyType === 'email'">
          <label for="emailCode">邮箱验证码</label>
          <input type="text" id="emailCode" v-model="registerForm.emailCode" required />
        </div>
        <div class="form-group">
          <button type="submit" class="register-button">注册</button>
        </div>
      </form>
      <div class="error-message" v-if="errorMessage">{{ errorMessage }}</div>
      <div class="login-link">
        已有账号？<a href="/login">立即登录</a>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'RegisterView',
  data() {
    return {
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
        verifyType: 'phone', // 默认使用手机验证
        phoneNumber: '',
        smsCode: '',
        email: '',
        emailCode: ''
      },
      errorMessage: '',
      smsDisabled: false,
      smsText: '发送验证码',
      emailDisabled: false,
      emailText: '发送验证码'
    }
  },
  methods: {
    async handleRegister() {
      // 验证密码是否一致
      if (this.registerForm.password !== this.registerForm.confirmPassword) {
        this.errorMessage = '两次输入的密码不一致'
        return
      }

      // 验证验证码
      if (this.registerForm.verifyType === 'phone' && !this.registerForm.smsCode) {
        this.errorMessage = '请输入短信验证码'
        return
      }
      if (this.registerForm.verifyType === 'email' && !this.registerForm.emailCode) {
        this.errorMessage = '请输入邮箱验证码'
        return
      }

      try {
        // 验证验证码
        const verifyResponse = await this.$axios.post('/vatti/verifyCode', {
          type: this.registerForm.verifyType,
          target: this.registerForm.verifyType === 'phone' ? this.registerForm.phoneNumber : this.registerForm.email,
          code: this.registerForm.verifyType === 'phone' ? this.registerForm.smsCode : this.registerForm.emailCode
        })

        if (verifyResponse.data.code !== 200) {
          this.errorMessage = verifyResponse.data.msg
          return
        }

        // 验证码验证通过，进行注册
        const response = await this.$axios.post('/system/customer', {
          userName: this.registerForm.username,
          password: this.registerForm.password,
          phoneNumber: this.registerForm.verifyType === 'phone' ? this.registerForm.phoneNumber : '',
          email: this.registerForm.verifyType === 'email' ? this.registerForm.email : '',
          status: '0'
        })
        if (response.data.code === 200) {
          // 注册成功，跳转到登录页面
          this.$router.push('/login')
        } else {
          this.errorMessage = response.data.msg
        }
      } catch (error) {
        this.errorMessage = '注册失败，请稍后重试'
        console.error('注册错误:', error)
      }
    },

    async sendSmsCode() {
      if (!this.registerForm.phoneNumber) {
        this.errorMessage = '请输入手机号码'
        return
      }

      try {
        const response = await this.$axios.post('/vatti/sendCode', {
          type: 'phone',
          target: this.registerForm.phoneNumber
        })

        if (response.data.code === 200) {
          // 发送成功，开始倒计时
          this.smsDisabled = true
          this.smsText = '60s后重发'
          let countdown = 60
          const timer = setInterval(() => {
            countdown--
            this.smsText = `${countdown}s后重发`
            if (countdown <= 0) {
              clearInterval(timer)
              this.smsDisabled = false
              this.smsText = '发送验证码'
            }
          }, 1000)
        } else {
          this.errorMessage = response.data.msg
        }
      } catch (error) {
        this.errorMessage = '发送验证码失败，请稍后重试'
        console.error('发送验证码错误:', error)
      }
    },

    async sendEmailCode() {
      if (!this.registerForm.email) {
        this.errorMessage = '请输入邮箱地址'
        return
      }

      try {
        const response = await this.$axios.post('/vatti/sendCode', {
          type: 'email',
          target: this.registerForm.email
        })

        if (response.data.code === 200) {
          // 发送成功，开始倒计时
          this.emailDisabled = true
          this.emailText = '60s后重发'
          let countdown = 60
          const timer = setInterval(() => {
            countdown--
            this.emailText = `${countdown}s后重发`
            if (countdown <= 0) {
              clearInterval(timer)
              this.emailDisabled = false
              this.emailText = '发送验证码'
            }
          }, 1000)
        } else {
          this.errorMessage = response.data.msg
        }
      } catch (error) {
        this.errorMessage = '发送验证码失败，请稍后重试'
        console.error('发送验证码错误:', error)
      }
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.register-box {
  width: 400px;
  padding: 40px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.register-box h2 {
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

.register-button {
  width: 100%;
  padding: 12px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
}

.register-button:hover {
  background-color: #66b1ff;
}

.error-message {
  margin-top: 15px;
  color: #f56c6c;
  text-align: center;
}

.login-link {
  margin-top: 20px;
  text-align: center;
  color: #666;
}

.login-link a {
  color: #409eff;
  text-decoration: none;
}

.login-link a:hover {
  text-decoration: underline;
}
</style>
