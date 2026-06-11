import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import './assets/css/global.css'

// Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

// 图标
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// ✅ 只创建一次 app
const app = createApp(App)

// 注册路由
app.use(router)

// 注册 Element Plus
app.use(ElementPlus, {
    locale: zhCn,
})

// 注册所有图标（只在同一个 app 上注册）
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

// ✅ 最后挂载
app.mount('#app')