import type { ResponseData } from "@/types/Common";
import { message } from "ant-design-vue";
import { useTeacherStore } from "@/stores/teacher";
import axios from "axios";
import router from "@/router";
import { ElMessage } from "element-plus";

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

const instance = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 5000,
  headers: { 'Content-Type': 'application/json' },
});

// 添加请求拦截器
instance.interceptors.request.use(function (config) {
  // 在发送请求之前做些什么
  if (config.url?.includes('/login')) return config;
  const userStore = useTeacherStore()
  const accessToken = userStore.doubleToken?.accessToken
  if (!accessToken) {
    router.replace('/login')
    return config
  }
  config.headers.Authorization = accessToken
  return config;
}, function (error) {
  // 对请求错误做些什么
  return Promise.reject(error);
});

// 添加响应拦截器
instance.interceptors.response.use(function (response) {
  // 2xx 范围内的状态码都会触发该函数。
  // 对响应数据做点什么
  const res = response.data as ResponseData<any>
  if (res.code < 200 || res.code >= 300) {
    if (res.message) message.error(res.message);
    return Promise.reject(res.message)
  }  
  //执行到这里,说明响应正常
  if (res.message) message.success(res.message)

  return response;
}, async function (error) {
  const originalRequest = error.config;

  // 如果已经重试过，直接返回错误
  if (originalRequest._retry) {
    return Promise.reject(error);
  }

  // 处理401状态码
  if (error.response?.status === 401) {
    const userStore = useTeacherStore();
    const refreshToken = userStore.doubleToken?.refreshToken;

    // 无RefreshToken，直接跳转登录页
    if (!refreshToken) {
      message.error('身份过期，请重新登录');
      userStore.clearToken();
      router.replace('/login');
      return Promise.reject(error);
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
      // 调用刷新token的方法
      await userStore.refreshToken();

      // 获取新的accessToken
      const newAccessToken = userStore.doubleToken?.accessToken;

      // 更新请求头中的Authorization
      originalRequest.headers.Authorization = newAccessToken;

      // 处理队列中的所有请求
      processQueue();

      // 重试当前请求
      return instance(originalRequest);
    } catch (refreshError) {
      // 刷新token失败，处理队列中的所有失败请求
      processQueue(refreshError);

      // 清理token并跳转到登录页
      ElMessage.error('登录状态已过期，请重新登录');
      userStore.clearToken();
      router.replace('/login');

      return Promise.reject(refreshError);
    } finally {
      isRefreshing = false;
    }
  }

  // 处理其他错误
  const errorMessage = error.response?.data?.message || '请求失败，请稍后重试';
  ElMessage.error(errorMessage);
  return Promise.reject(error);
});

export default instance;