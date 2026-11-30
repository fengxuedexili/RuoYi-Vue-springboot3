

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'

import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import axios from 'axios'

const app = createApp(App)

// 配置Axios
axios.defaults.baseURL = 'http://localhost:8080'
axios.defaults.headers.common['Content-Type'] = 'application/json'

// 请求拦截器，添加token
axios.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.common['Authorization'] = 'Bearer ' + token
  }
  return config
})

// 响应拦截器
axios.interceptors.response.use(response => {
  return response
}, error => {
  // 处理401未授权错误
  if (error.response && error.response.status === 401) {
    // 跳转到登录页面
    router.push('/login')
  }
  return Promise.reject(error)
})

app.config.globalProperties.$axios = axios

app.use(router)
app.use(ElementPlus)

app.mount('#app')
