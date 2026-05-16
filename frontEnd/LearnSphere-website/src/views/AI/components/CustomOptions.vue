<template>
  <!--自定义选项栏 -->
 <transition name="fade">
    <ul class="custom-options" v-show="showOptions" ref="customOptionsRef">
      <slot></slot>
    </ul>
  </transition>
</template>

<script setup lang="ts">
import { ref,onMounted } from 'vue';
const customOptionsRef=ref<HTMLElement | null>(null)
//控制选项栏的显示与隐藏
const showOptions=ref(false)
onMounted(()=>{
   window.addEventListener('click',(e:MouseEvent)=>{
    if(customOptionsRef.value&&!customOptionsRef.value.contains(e.target as Node)) {
           showOptions.value=false 
    }
  })
})
//显示自定义选项栏
function showCustomOptions(){
  showOptions.value=true
}
//隐藏自定义选项栏
function hideCustomOptions(){
  showOptions.value=false
}
defineExpose({
 showCustomOptions,
 hideCustomOptions
})
</script>

<style scoped lang="less">
// 添加过渡动画样式
.fade-enter-active, .fade-leave-active {
  transition: all 0.1s ease-out;
  transform-origin: top right; // 设置变换原点，可根据需要调整
}
.fade-enter-from {
  transform: scale(0);
}

.fade-enter-to {
  transform: scale(1);
}

.fade-leave-from {
  transform: scale(1);
}

.fade-leave-to {
  transform: scale(0);
}
.custom-options{
  z-index: 2;
  padding: 5px;
  width: 160px;
  background-color: #FFFFFF;
  border-radius: 6px;
  box-shadow: 0px 0px 4px rgba(0, 0, 0, 0.12);
  :deep(li){
    color: #333;
    cursor: pointer;
    border-radius: 6px;
    display: flex;
    align-items: center;
    height: 38px;
    padding: 0 10px;
    white-space: nowrap;
    overflow: hidden;
    user-select: none;
    &:hover{
      background-color: #F4F5F5;
    }
  }
}
</style>