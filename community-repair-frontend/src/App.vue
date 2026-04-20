<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
import { useUserStore } from './stores/user'

const userStore = useUserStore()
// Load persisted session immediately so child views can safely read userInfo in onMounted.
userStore.loadUserInfo()
</script>


<style>
#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', SimSun, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
  min-height: 100vh;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
</style>
