import { computed, createApp } from 'vue'
import { createPinia } from 'pinia'
import 'echarts'
import ECharts from 'vue-echarts'
import 'element-plus/dist/index.css';
import 'bootstrap'
import 'bootstrap/dist/css/bootstrap.css'; // 引入 bootstrap 的 CSS
import 'bootstrap-icons/font/bootstrap-icons.css' //引入 bootstrap 的 图标库
import '@layui/layui-vue/lib/index.css'
import 'ant-design-vue/dist/reset.css';
import 'md-editor-v3/lib/style.css';
import 'md-editor-v3/lib/preview.css';
import '@/main.css'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import SvgIcon from '@/components/SvgIcon.vue'
import Antd from 'ant-design-vue';
import App from './App.vue'
import router from './router'
import '@/assets/Iconfont/Iconfont.js'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import Loading from './components/Loading.vue';
import { useLoadingStore } from '@/stores/Loading';
const app = createApp(App)
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)
app.use(pinia)
app.component('Loading', Loading);
app.component('v-chart', ECharts)
const loadingStore = useLoadingStore();
app.provide('isLoading', computed(() => loadingStore.isLoading));

app.use(ElementPlus, {
  locale: zhCn,
})
app.use(Antd)
// 自定义指令(聚焦)
app.directive('focus', (el) => {
  const target = el as HTMLInputElement
  target.focus()
})
app.use(router)
app.component('SvgIcon', SvgIcon)
app.mount('#app')
