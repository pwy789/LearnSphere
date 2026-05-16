import 'element-plus/dist/index.css';
import 'bootstrap'
import 'bootstrap/dist/css/bootstrap.css'; // 引入 bootstrap 的 CSS
import 'bootstrap-icons/font/bootstrap-icons.css'
import 'ant-design-vue/dist/reset.css';
import 'video.js/dist/video-js.css'
import '@/main.css'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import VueVideoPlayer from '@videojs-player/vue'
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import App from './App.vue'
import router from './router'
import Layui from '@layui/layui-vue'
import Antd from 'ant-design-vue';
import '@layui/layui-vue/lib/index.css'
import ECharts from 'vue-echarts'
import 'echarts'
const app = createApp(App)
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)
app.use(pinia)
app.use(router)
app.use(Layui)
app.use(Antd)
app.use(VueVideoPlayer)
app.component('v-chart', ECharts)
app.use(ElementPlus, {
  locale: zhCn,
})
// 自定义指令(使输入框获取焦点)
app.directive('focus', {
  mounted(el) {
    const element = el as HTMLInputElement

    element.focus()

  },
})
app.mount('#app')
