<template>
  <!-- 蒙层 -->
  <div 
    class="message-box-mask" 
    v-if="visible"
  ></div>
  
  <!-- 弹窗主体 -->
  <div class="message-box" v-if="visible">
    <!-- 关闭图标 -->
    <div class="message-box-close" @click="handleClose">
      <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <line x1="18" y1="6" x2="6" y2="18"></line>
        <line x1="6" y1="6" x2="18" y2="18"></line>
      </svg>
    </div>
    
    <!-- 自定义内容区域（插槽） -->
    <div class="message-box-content">
      <div class="top">
 <AboutIcon size="48px" color="#FFC107" v-if="props.type==='warning'"/>
 <SuccessIcon size="48px" color="#4CAF50" v-if="props.type==='success'"/>
 <ErrorIcon size="48px" color="#FF4D4F" v-if="props.type==='error'"/>
 <span>温馨提示</span>
      </div>
     <div class="content">
<slot></slot>
     </div>
      
    </div>
    
    <!-- 确认按钮 -->
    <div class="message-box-confirm">
      <button @click="handleConfirm">
        <slot name="confirmText">确认</slot>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import {AboutIcon,SuccessIcon,ErrorIcon} from '@layui/icons-vue'
// 定义组件属性
const props= defineProps({
  // 控制弹窗显示/隐藏
  visible: {
    type: Boolean,
    required: true,
    default: false
  },
  type:{
    type:  String as () => 'success' | 'warning' | 'error',
    required:false,
    default:'warning'
  }
});

// 定义事件
const emit = defineEmits<{
  // 确认按钮点击事件
  (e:'close'): void
  (e: 'confirm'): void;
}>();

// 关闭弹窗
const handleClose = () => {
  emit('close');
};
// 确认按钮点击
const handleConfirm = () => {
  emit('confirm');
};
</script>

<style scoped lang="less">
// 蒙层样式
.message-box-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
}

// 弹窗主体样式
.message-box {
  position: absolute;
  width: 500px;
  background-color: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  z-index: 1001;
  left: 50%;
  top: 50%;
  transform: translate(-50%,-50%);

  // 关闭图标样式
  &-close {
    position: absolute;
    top: 16px;
    right: 16px;
    cursor: pointer;
    color: #999;
    transition: color 0.2s;

    &:hover {
      color: #333;
    }
  }

  // 内容区域样式
  &-content {
    margin-bottom: 24px;
    min-height: 100px; // 确保内容区域有基础高度
    line-height: 1.5;
    font-size: 16px;
  }

  // 确认按钮样式
  &-confirm {
    text-align: center;

    button {
      padding: 8px 24px;
      background-color: #1890ff;
      color: #fff;
      border: none;
      border-radius: 4px;
      cursor: pointer;
      font-size: 14px;
      transition: background-color 0.2s;

      &:hover {
        background-color: #096dd9;
      }

      &:active {
        background-color: #0050b3;
      }
    }
  }
}
.message-box-content{
 .top{
   display: flex;
   align-items: center;
   span{
    margin-left: 10px;
   }
 }
 .content{
  padding-left: 60px;
 }
}
</style>