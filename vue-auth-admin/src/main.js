import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(ElementPlus, {
  // 主题色配置
  colors: {
    primary: '#6366f1',
    success: '#22c55e',
    warning: '#f59e0b',
    danger: '#ef4444',
  },
})

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.mount('#app')

// 全局样式覆盖
const style = document.createElement('style')
style.textContent = `
  :root {
    --el-color-primary: #6366f1;
    --el-color-primary-light-3: #818cf8;
    --el-color-primary-light-5: #a5b4fc;
    --el-color-primary-light-7: #c7d2fe;
    --el-color-primary-light-8: #ddd6fe;
    --el-color-primary-light-9: #eef2ff;
    --el-color-primary-dark-2: #4f46e5;
    --el-border-radius-base: 8px;
  }
  .el-button--primary {
    --el-button-bg-color: #6366f1;
    --el-button-border-color: #6366f1;
    --el-button-hover-bg-color: #4f46e5;
    --el-button-hover-border-color: #4f46e5;
  }
  .el-breadcrumb__inner.is-link { color: #6366f1 !important; }
  .el-breadcrumb__inner { color: #666 !important; }
  .el-pagination button:hover { color: #6366f1 !important; }
  .el-pager li.is-active { color: #6366f1 !important; }
  .el-switch.is-checked .el-switch__core { border-color: #6366f1 !important; background-color: #6366f1 !important; }
  .el-checkbox__input.is-checked .el-checkbox__inner { background-color: #6366f1 !important; border-color: #6366f1 !important; }
  .el-radio__input.is-checked .el-radio__inner { border-color: #6366f1 !important; background: #6366f1 !important; }
  .el-select-dropdown__item.selected { color: #6366f1 !important; }
`
document.head.appendChild(style)
