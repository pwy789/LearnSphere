import type { ResponseData } from "@/types/Common";
import { message } from "ant-design-vue";
import axios from "axios";
import { useUserStore } from "@/stores/User";
import { useLoadingStore } from '@/stores/Loading';
const instance = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 5000,
  headers: { 'Content-Type': 'application/json' },
});

// 用于存储等待重试的请求队列
let isRefreshing = false;
let failedQueue: Array<{
  resolve: (value: any) => void;
  reject: (reason?: any) => void;
  config: any;
}> = [];

// 处理队列中的请求
const processQueue = (error: any = null) => {
  failedQueue.forEach(promise => {
    if (error) {
      promise.reject(error);
    } else {
      // 重新发送请求
      instance(promise.config)
        .then(response => promise.resolve(response))
        .catch(err => promise.reject(err));
    }
  });
  failedQueue = [];
};

// 添加请求拦截器
instance.interceptors.request.use(function (config) {
  // 在发送请求之前做些什么
  if (config.url?.includes('/login')) return config
  const userStore = useUserStore()
  if (userStore.doubleToken) config.headers.Authorization = userStore.doubleToken.accessToken
  const loadingStore = useLoadingStore();
  loadingStore.startLoading(); // 触发加载
  return config;
}, function (error) {
  // 对请求错误做些什么
  const loadingStore = useLoadingStore();
  loadingStore.endLoading(); // 出错时结束加载
  return Promise.reject(error);
});

// 添加响应拦截器
instance.interceptors.response.use(function (response) {
  const loadingStore = useLoadingStore();
  loadingStore.endLoading(); // 请求完成，结束加载
  const res = response.data as ResponseData<any>
  if (res.code < 200 || res.code >= 300) {
    if (res.message) message.error({
      content: res.message,
      style: {
        zIndex: 9999
      }
    })
    return Promise.reject(res.message)
  }
  //执行到这里,说明响应正常
  if (res.message) message.success({
    content: res.message,
    style: {
      zIndex: 9999
    }
  })
  return response;
}, async function (error) {


  const loadingStore = useLoadingStore();
  loadingStore.endLoading(); // 响应出错时结束加载
  const originalRequest = error.config;
  if (originalRequest._retry) {
    return Promise.reject(error);
  }
  if (error.status === 401) {
    const userStore = useUserStore()
    const refreshToken = userStore.doubleToken?.refreshToken
    if (!refreshToken) {
      message.error('身份过期，请重新登录');
      userStore.removeUserInfo()
      return
    }
    // 如果正在刷新token，将当前请求加入队列
    if (isRefreshing) {
      return new Promise((resolve, reject) => {
        failedQueue.push({ resolve, reject, config: originalRequest });
      });
    }
    // 标记正在刷新token
    isRefreshing = true;
    originalRequest._retry = true;
    try {
      const newAccessToken = await userStore.refreshToken(refreshToken);
      // 更新请求头中的Authorization
      originalRequest.headers.Authorization = newAccessToken;
      // 处理队列中的所有请求
      processQueue();
      // 重试当前请求
      return instance(originalRequest);
    } catch {
      message.error('登录状态已过期，请重新登录');
      userStore.removeUserInfo()
    } finally {
      isRefreshing = false;
    }

  }
  // 超出 2xx 范围的状态码都会触发该函数。
  // 对响应错误做点什么
  return Promise.reject(error);
});

export default instance;