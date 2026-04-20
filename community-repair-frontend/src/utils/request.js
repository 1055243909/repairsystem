import axios from 'axios'

// 创建axios实例，禁用withCredentials
const request = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  withCredentials: false // 重要：禁用凭证
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    console.log('发送请求:', config.method, config.url)
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    console.log('收到响应:', response.status, response.config.url)
    return response.data
  },
  (error) => {
    console.error('请求错误:', error.response?.status, error.config?.url)
    return Promise.reject(error)
  }
)

export default request
