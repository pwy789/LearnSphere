<template>
  <!-- 轻量级加载指示器，无容器边框 -->
  <div class="loading-overlay" v-if="isLoading">
    <div class="loading-spinner">
      <div class="spinner-ring"></div>
      <div class="spinner-ring"></div>
      <div class="spinner-ring"></div>
      <div class="spinner-ring"></div>
    </div>
    <span class="loading-text">加载中...</span>
  </div>
</template>

<script setup lang="ts">
import { inject } from 'vue';

// 从全局注入获取加载状态
const isLoading = inject<boolean>('isLoading', false);
</script>

<style scoped>
.loading-overlay {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 9999;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 8px;
  backdrop-filter: blur(2px);
}

/* 双环旋转加载动画 */
.loading-spinner {
  position: relative;
  width: 48px;
  height: 48px;
}

.spinner-ring {
  position: absolute;
  border-radius: 50%;
  border: 3px solid transparent;
  box-sizing: border-box;
  animation: spinnerRotate 1.5s linear infinite;
}

.spinner-ring:nth-child(1) {
  width: 100%;
  height: 100%;
  border-color: #4a90e2 transparent transparent transparent;
  animation-delay: 0.25s;
}

.spinner-ring:nth-child(2) {
  width: calc(100% - 12px);
  height: calc(100% - 12px);
  border-color: transparent transparent #50c878 transparent;
  animation-delay: 0.5s;
  top: 6px;
  left: 6px;
}

.spinner-ring:nth-child(3) {
  width: calc(100% - 24px);
  height: calc(100% - 24px);
  border-color: transparent transparent transparent #ff6b6b;
  animation-delay: 0.75s;
  top: 12px;
  left: 12px;
}

.spinner-ring:nth-child(4) {
  width: calc(100% - 36px);
  height: calc(100% - 36px);
  border-color: #ffd93d transparent transparent transparent;
  animation-delay: 1s;
  top: 18px;
  left: 18px;
}

.loading-text {
  color: #333;
  font-size: 14px;
  font-weight: 500;
  text-align: center;
  padding: 4px 8px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 4px;
}

@keyframes spinnerRotate {
  0% {
    transform: rotate(0deg);
  }

  100% {
    transform: rotate(360deg);
  }
}
</style>