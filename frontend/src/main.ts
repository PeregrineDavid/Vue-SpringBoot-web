import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import './assets/styles/main.css'

// Element Plus 只在后台使用（手册 §5），因此不在入口整包注册。
// 后台组件在各管理页内按需 import，样式由 AdminLayout 懒加载，
// 这样公开站的首屏完全不会带上 Element Plus。
const app = createApp(App)
app.use(createPinia())
app.use(router)
app.mount('#app')
