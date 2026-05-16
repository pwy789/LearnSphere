<template>
 <div class="paginate">
       
        <!-- 上一页 -->
         <div class="pre-page page-operate"  :class="{'not-allowed':curPage===1}" @click="curPageReduce">上一页</div>
         <!-- 页码 -->
          <ul class="page-num">
            <!-- 第一页 -->
             <li @click="goPage(1)" :class="{'pageActive':curPage===1}">1</li>
            <!-- 省略号 -->
                   <li v-show="showFrontEllipsis">...</li>
                 <!-- 中间页码 -->
                  <li v-for="i in showPages" :key="i" @click="goPage(i)" :class="{'pageActive':curPage===i}">{{ i }}</li>
                 <!-- 省略号 -->
  <li v-show="showBackEllipsis">...</li>
                   <!-- 最后一页 -->
                  <li @click="goPage(pageNum)" :class="{'pageActive':curPage===pageNum}"  v-if="pageNum>1">{{ pageNum }}</li>
          </ul>
          <!-- 下一页 -->
          <div class="page-operate"  :class="{'not-allowed':curPage>=pageNum}" @click="curPageAdd">下一页</div>
      </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';

const props=defineProps<{
  total:number,
  pageSize:number
}>()
const emit=defineEmits(['previousPage','nextPage','jumpPage'])
//当前页码
const curPage=ref(1)

//页码数
const pageNum=computed(()=>{
  return Math.ceil(props.total/props.pageSize)
})
//跳转页面
const goPage=(page:number)=>{
   curPage.value=page
   emit('jumpPage',curPage.value)
}
//上一页
const curPageReduce=()=>{
  if(curPage.value>1){ 
    curPage.value--
    emit('previousPage',curPage.value)
  }
}
//下一页
const curPageAdd=()=>{
  if(curPage.value<pageNum.value){ 
    curPage.value++
    emit('nextPage',curPage.value)
  }
}
//计算中间应该显示的页码
const showPages = computed(() => {
 const totalPage = pageNum.value;
  const currentPage = curPage.value;

  // 总页数小于等于7时，直接显示除第一页和最后一页外的所有页
  if (totalPage <= 7) {
    return Array.from({ length: totalPage - 2 }, (_, i) => i + 2); // [2,3,...,totalPage-1]
  }
  // 当前页在最后六页内，显示倒数五个页码
  if (currentPage >= totalPage - 5) {
    const start = totalPage - 5;
    return Array.from({ length: 5 }, (_, i) => start + i);
  }

  // 当前页在前六页内，显示 [2,3,4,5,6]
  if (currentPage <= 6) {
    return [2, 3, 4, 5, 6];
  }


  // 中间页，显示当前页前后各两个页码
  return [currentPage - 2, currentPage - 1, currentPage, currentPage + 1, currentPage + 2];
  

});
//前省略号
const showFrontEllipsis = computed(() => {
  // 总页数>7时，且中间页码的第一个数字>2时显示
  return pageNum.value > 7 && showPages.value[0] > 2
})
//后省略号
const showBackEllipsis = computed(() => {
  // 总页数>7时，且中间页码的最后一个数字<倒数第二页时显示
  return pageNum.value > 7 && showPages.value[showPages.value.length - 1] < pageNum.value - 1
})
</script>

<style scoped lang="less">
.paginate{
  margin: 50px;
  display: flex;
  justify-content: center;
  height: 30px;
  line-height: 30px;
  font-size: 12px;
  .pre-page{
    margin-right: 10px;
  }
  .page-operate{
    user-select: none;
    cursor: pointer;
    transition: all 0.2s;
    padding: 0 12px;
     border-radius: 2px;
     height: 100%;
     background-color: #FFFFFF;
     color: #333333;
     text-align: center;
    
   &:hover{
    background-color: #55B929;
    color: #FFFFFF;
   }
     //不允许
   &.not-allowed{
    cursor: not-allowed;
    background-color: #FFFFFF;
    color: #333333;
   }
  }
  .page-num{
   display: flex;
   li{
     user-select: none;
    cursor: pointer;
    padding: 0 12px;
    background-color: #FFFFFF;
    margin-right: 10px;
       &:hover{
    background-color: #55B929;
    color: #FFFFFF;
   }
   &.pageActive{
      background-color: #55B929;
    color: #FFFFFF;
   }
   }
  
  }

}
</style>