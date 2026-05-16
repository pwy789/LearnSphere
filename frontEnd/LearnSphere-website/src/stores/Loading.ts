// src/store/loading.ts
import { defineStore } from 'pinia';

export const useLoadingStore = defineStore('loading', {
  state: () => ({
    isLoading: false, // 全局加载状态
    requestCount: 0 // 请求计数器（处理并发请求）
  }),
  actions: {
    // 开始加载（请求数+1）
    startLoading() {
      this.requestCount++;
      this.isLoading = true;
    },
    // 结束加载（请求数-1，直到0才关闭）
    endLoading() {
      if (this.requestCount > 0) {
        this.requestCount--;
      }
      if (this.requestCount === 0) {
        this.isLoading = false;
      }
    }
  }
});