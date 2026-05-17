import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate' // 引入插件
import App from './App.vue'
import router from './router'

//引入初始化样式文件
import '@/styles/common.scss'


//导入
const app = createApp(App)
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)

//得到实例
app.use(pinia)
app.use(router)
app.mount('#app')
