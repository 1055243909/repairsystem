import { createApp } from 'vue'
import { createPinia } from 'pinia'  // 导入 Pinia
import App from './App.vue'
import router from './router'

// 引入Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const app = createApp(App)
const pinia = createPinia()  // 创建 Pinia 实例

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 按正确顺序安装插件
app.use(pinia)      // 先安装 Pinia
app.use(router)     // 再安装路由
app.use(ElementPlus) // 最后安装 Element Plus

app.mount('#app')
