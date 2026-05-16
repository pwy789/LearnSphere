<!-- 音频波动组件 -->
 <template>
  <div class="wave-container">
    <!-- 3个竖条，通过CSS控制动画延迟 -->
    <div class="bar bar1"></div>
    <div class="bar bar2"></div>
    <div class="bar bar3"></div>
  </div>
</template>

<style scoped>
.wave-container {
  display: flex;
  gap: 4px; /* 竖条间距 */
  margin-right: 10px;
}

.bar {
  width: 4px;
  height: 10px;
  background: #ff7b9c; /* 粉色 */
  animation: wave-scroll 1s infinite ease-in-out;
}

/* 延迟动画，让竖条滚动有错落感 */
.bar2 { animation-delay: 0.2s; }
.bar3 { animation-delay: 0.4s; }

@keyframes wave-scroll {
  0%, 100% { transform: scaleY(1); } /* 初始/结束高度 */
  50% { transform: scaleY(0.4); }   /* 中间高度缩放 */
}
</style>