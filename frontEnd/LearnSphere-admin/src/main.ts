import 'element-plus/dist/index.css';
import '@layui/layui-vue/lib/index.css'
import 'bootstrap'
import 'bootstrap/dist/css/bootstrap.css'; // 引入 bootstrap 的 CSS
import 'bootstrap-icons/font/bootstrap-icons.css'
import 'ant-design-vue/dist/reset.css';
import '@/main.css'
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import Antd from 'ant-design-vue';
import App from './App.vue'
import router from './router'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import 'echarts'
import ECharts from 'vue-echarts'
const app = createApp(App)
app.component('v-chart', ECharts)
app.use(Antd);
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)
app.use(pinia)
app.use(router)
app.directive('focus', (el) => {
  const target = el as HTMLInputElement
  target.focus()
})
app.mount('#app')
