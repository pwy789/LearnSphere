<template>

   <ul class="back-top-component">
    <!-- ai -->
      <li class="ai" @click="toAI">
       <img src="@/assets/ai-logo.jpg">
      </li>
      <!-- 回到顶部 -->
      <li class="toTop" @click="toTop">
      <SvgIcon icon-name="icon-huidaodingbu" class-name="toTopSvg"></SvgIcon>
      <p class="text">顶部</p>
      </li>
   </ul>
</template>

<script setup lang="ts">
import SvgIcon from './SvgIcon.vue';
const props=defineProps<{
  scrollTarget:HTMLElement
}>()
//回到顶部
const toTop=()=>{
  if (props.scrollTarget) {
   props.scrollTarget.scrollTo({
  top: 0,
  behavior: 'smooth'
});
  }
}
const toAI=()=>{
  window.open('/ai/chat','_blank')
}
</script>

<style scoped lang="less">
.back-top-component{
  position: fixed;
  right: 20px;
  bottom: 50px;
  .ai{
    cursor: pointer;
    margin-bottom: 30px;
    img{
      border-radius: 8px;
      width: 55px;
      height: 55px;
    }
  }
  .toTop{
     cursor: pointer;
    display: flex;
    flex-direction: column;
    background-color: #FFFFFF;
    border: 1px solid #E6E6E6;
    align-items: center;
    .toTopSvg{
      font-size: 25px;
     
    }
    .text{
      user-select: none;
      font-size: 12px;
      color: #666666;
      &:hover{
         color: #FFFFFF;
      }
    }
    &:hover{
      background-color: #00CC7E;
     
    }
  }
}
</style>