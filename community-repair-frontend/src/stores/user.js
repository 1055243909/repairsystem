import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authAPI } from '../api/auth'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)
  const isLoggedIn = ref(false)

  const setUserInfo = (user) => {
    userInfo.value = user
    isLoggedIn.value = true
    // 使用 sessionStorage 实现标签页独立登录
    const userData = {
      ...user,
      loginTime: Date.now()
    }
    sessionStorage.setItem('userInfo', JSON.stringify(userData))
  }

  const clearUserInfo = () => {
    userInfo.value = null
    isLoggedIn.value = false
    sessionStorage.removeItem('userInfo')
  }

  const loadUserInfo = () => {
    const storedUser = sessionStorage.getItem('userInfo')
    if (storedUser) {
      try {
        const userData = JSON.parse(storedUser)
        userInfo.value = userData
        isLoggedIn.value = true
      } catch (error) {
        console.error('解析用户信息失败:', error)
        clearUserInfo()
      }
    }
  }

  const login = async (loginData) => {
    try {
      const response = await authAPI.login(loginData)
      if (response.success) {
        setUserInfo(response.user)
        return { success: true, user: response.user }
      } else {
        return { success: false, message: response.message }
      }
    } catch (error) {
      console.error('登录失败:', error)
      return { success: false, message: '网络错误，请稍后重试' }
    }
  }

  return {
    userInfo,
    isLoggedIn,
    setUserInfo,
    clearUserInfo,
    loadUserInfo,
    login
  }
})
