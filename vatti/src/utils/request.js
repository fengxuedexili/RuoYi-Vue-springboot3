import axios from 'axios'
import { ElNotification, ElMessageBox, ElMessage, ElLoading } from 'element-plus'
import { tansParams, blobValidate } from "@/utils/ruoyi"
import { API_BASE_URL } from "@/utils/asset"

let downloadLoadingInstance
// 是否显示重新登录
export let isRelogin = { show: false }

axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8'
// 创建axios实例
const service = axios.create({
  // axios中请求配置有baseURL选项，表示请求URL公共部分（由 .env 文件提供）
  baseURL: API_BASE_URL || undefined,
  // 超时
  timeout: 10000
})

// request拦截器
service.interceptors.request.use(config => {
  // 是否需要设置 token
  const isToken = (config.headers || {}).isToken === false
  // 是否需要防止数据重复提交
  const isRepeatSubmit = (config.headers || {}).repeatSubmit === false
  // 间隔时间(ms)，小于此时间视为重复提交
  const interval = (config.headers || {}).interval || 1000
  if (!isToken) {
    // 这里可以添加token逻辑
  }
  // get请求映射params参数
  if (config.method === 'get' && config.params) {
    let url = config.url + '?' + tansParams(config.params)
    url = url.slice(0, -1)
    config.params = {}
    config.url = url
  }
  return config
}, error => {
    console.log(error)
    Promise.reject(error)
})

// 响应拦截器
service.interceptors.response.use(res => {
    // 未设置状态码则默认成功状态
    const code = res.data.code || 200
    // 获取错误信息
    const msg = res.data.msg || '操作成功'
    // 静默模式：请求头 silent=true 时不弹出错误提示（用于 404 页面、列表内联错误等场景）
    const silent = res.config && res.config.headers && res.config.headers.silent === true
    // 二进制数据则直接返回
    if (res.request.responseType ===  'blob' || res.request.responseType ===  'arraybuffer') {
      return res.data
    }
    if (code === 401) {
      // 检查请求是否设置了isToken: false，如果是则不显示登录弹窗
      const isToken = res.config.headers && res.config.headers.isToken === false
      if (!isToken && !isRelogin.show) {
        isRelogin.show = true
        ElMessageBox.confirm('登录状态已过期，您可以继续留在该页面，或者重新登录', '系统提示', { confirmButtonText: '重新登录', cancelButtonText: '取消', type: 'warning' }).then(() => {
          isRelogin.show = false
          location.href = '/login'
      }).catch(() => {
        isRelogin.show = false
      })
    }
      // 如果设置了isToken: false，即使返回401也继续处理响应
      if (isToken) {
        return res.data
      }
      return Promise.reject('无效的会话，或者会话已过期，请重新登录。')
    } else if (code === 500) {
      if (!silent) {
        ElMessage({ message: msg, type: 'error' })
      }
      return Promise.reject(new Error(msg))
    } else if (code !== 200) {
      if (!silent) {
        ElNotification.error({ title: msg })
      }
      const error = new Error(msg)
      error.code = code
      return Promise.reject(error)
    } else {
      return res.data
    }
  },
  error => {
    console.log('err' + error)
    let { message } = error
    if (message == "Network Error") {
      message = "后端接口连接异常"
    } else if (message.includes("timeout")) {
      message = "系统接口请求超时"
    } else if (message.includes("Request failed with status code")) {
      message = "系统接口" + message.slice(-3) + "异常"
    }
    ElMessage({ message: message, type: 'error', duration: 5 * 1000 })
    return Promise.reject(error)
  }
)

// 通用下载方法
// export function download(url, params, filename, config) {
//   downloadLoadingInstance = ElLoading.service({ text: "正在下载数据，请稍候", spinner: "el-icon-loading", background: "rgba(0, 0, 0, 0.7)", })
//   return service.post(url, params, {
//     transformRequest: [(params) => { return tansParams(params) }],
//     headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
//     responseType: 'blob',
//     ...config
//   }).then(async (data) => {
//     const isBlob = blobValidate(data)
//     if (isBlob) {
//       const blob = new Blob([data])
//       // 简单的文件下载实现
//       const url = URL.createObjectURL(blob)
//       const link = document.createElement('a')
//       link.href = url
//       link.download = filename
//       document.body.appendChild(link)
//       link.click()
//       document.body.removeChild(link)
//       URL.revokeObjectURL(url)
//     } else {
//       const resText = await data.text()
//       const rspObj = JSON.parse(resText)
//       const errMsg = rspObj.msg || '下载失败'
//       ElMessage.error(errMsg)
//     }
//     downloadLoadingInstance.close()
//   }).catch((r) => {
//     console.error(r)
//     ElMessage.error('下载文件出现错误，请联系管理员！')
//     downloadLoadingInstance.close()
//   })
// }

export default service