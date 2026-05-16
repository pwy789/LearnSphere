<script setup lang="ts">
import { getMyCourseAPI } from '@/apis/Course';;
import type { myCourse } from '@/types/Course';
import { SearchIcon,ClearIcon } from '@layui/icons-vue';
import { reactive, ref,onMounted } from 'vue';
import { LayLoading,LayEmpty } from '@layui/layui-vue';
import router from '@/router';
//用户搜索的条件
const searchCondition=reactive({  
    page:1,
    pageSize:12,
    search:'', //搜索的课程名称
    total:0
})
const myCourseData=ref<myCourse[]>([])
// 控制加载的显示与隐藏
const loadingFlag=ref(false)
onMounted(async()=>{
  // 获取第一页的我的课程数据
   await getMyCourse()
})
// 获取我的课程
const getMyCourse=async()=>{
  loadingFlag.value=true
 const courseRes= await getMyCourseAPI(searchCondition)
 if(!courseRes.data.data.data) return
 if(myCourseData.value.length>0){
  myCourseData.value.push(...courseRes.data.data.data)
 }else{
 myCourseData.value=courseRes.data.data.data
 }
 searchCondition.total=courseRes.data.data.total
  loadingFlag.value=false
}
const courseListRef=ref<HTMLUListElement | null>(null)
// 处理滚动事件
const handleScroll = () => {
  const container = courseListRef.value;
  if (!container) return;
  // 获取滚动信息
  const { scrollTop, scrollHeight, clientHeight } = container;
  
  // 判断是否滚动到底部（允许一些误差）
  if (scrollTop + clientHeight >= scrollHeight - 10) {
    // 调用加载下一页数据的函数
     loadNextPage();
  }
}
let nextPageTimer:number| null = null
// 获取下一页数据
const loadNextPage=()=>{
  const page= searchCondition.page
  const pageSize=searchCondition.pageSize
  const total=searchCondition.total
  const maxPage=Math.ceil(total/pageSize)
  if(page===maxPage) return
    if(nextPageTimer) return
    nextPageTimer=setTimeout(async()=>{
     searchCondition.page++
      await getMyCourse() 
      nextPageTimer=null
    },500)
}
// 搜索
const search=()=>{
  myCourseData.value=[]
  searchCondition.page=1
  getMyCourse()
}
// 查看我的课程详情
const myCourseDetail=(courseId:string)=>{
 router.push(`/personalCenter/myCourseDetail/${courseId}`)
}
</script>
<template>
  <div class="myCourse">
     <!-- 白板背景容器 -->
      <div class="white-board">
     <!-- 搜索框 -->
      <div class="search">
        <!-- 输入框 -->
         <input type="text" placeholder="搜索" v-model="searchCondition.search">
        <!-- 清除图标 -->
         <ClearIcon size="15px"
          class="clearIcon" color="#E1E1E5" 
          v-show="searchCondition.search"
          @click="searchCondition.search=''"></ClearIcon>
          <!-- 搜索图标 -->
           <SearchIcon class="searchIcon" size="20px" @click="search"></SearchIcon>
      </div>
      <!-- 课程列表 -->
       <ul class="course-list" @scroll="handleScroll" ref="courseListRef" v-if="myCourseData.length>0">
          <li class="course-item" v-for="item in myCourseData" :key="item.id">
            <!-- 课程封面 -->
                <img :src="item.coverUrl" class="cover" alt="课程封面" @click="myCourseDetail(item.id)">
            <!-- 学习进度 -->
            <div class="course-progress" @click="myCourseDetail(item.id)" v-if="item.progress.curViewSection">
            <p>章节进度：{{item.progress.curViewSection}}/{{item.progress.sectionTotal}}</p>
            <!-- 进度条 -->
             <div class="progress-container">
               <el-progress :percentage="(item.progress.curViewSection/item.progress.sectionTotal)*100" :stroke-width="10" :show-text="false"/>
               <!-- 百分比描述 -->
                <span class="percent">{{Math.ceil((item.progress.curViewSection/item.progress.sectionTotal)*100)}}%</span>
             </div>
            </div>
            <!-- 课程标题 -->
            <p class="title" @click="myCourseDetail(item.id)">{{item.name}}</p>
            <!-- 授课老师 -->
             <p class="teacher">{{item.teacherName}}</p>
          </li>
           <!-- 加载 -->
          <lay-loading class="loading" v-show="loadingFlag"></lay-loading>
       </ul>
       <lay-empty v-else></lay-empty>
      </div>
  </div>
</template>



<style scoped lang="less">
.myCourse{
  height: 100%;
  background-color: #F2F4F7;
  padding: 30px;
}
// 白板背景
.white-board{
  height: 100%;
  border-radius: 6px;
  background-color: #FFFFFF;
  margin: 0 auto;
  padding: 20px;
  .search{
    overflow: hidden;
    padding-left: 20px;
    position: relative;
    width: 200px;
    height: 40px;
    border: 1px solid #D4D6D9;
    border-radius: 20px;
    cursor: text;
    margin-bottom: 30px;
    input{
      height: 100%;
      border: none;
      width: 120px;
      &:focus{
        outline: none;
      }
    }
    &:hover{
      border: 1px solid #3A8BFF;
    }
    .searchIcon{
      cursor: pointer;
      position: absolute;
      right: 15px;
      top: 22%;
      &:hover{
        color: #3A8BFF;
      }
    }
    .clearIcon{
      cursor: pointer;
      position: absolute;
      right: 40px;
      top: 30%;
    }
  }
}
//课程列表
.course-list{
  display: flex;
  height: 660px;
  flex-wrap: wrap;
  gap: 35px;
  overflow: scroll;
  .course-item{
    width: 240px;
    border-radius: 8px;
    overflow: hidden;
    position: relative;
      img{
      width: 100%;
      height: 130px;
       border-radius: 8px; // 可选：添加圆角使效果更美观
       transition: box-shadow 0.1s ease-in-out;
       cursor: pointer;
      &:hover{
         box-shadow: 0 4px 6px rgba(0, 0, 0, 0.4);
      }
      }
    .course-progress{
      padding: 12px;
      position: absolute;
      display: flex;
      justify-content: space-between;
      align-items: center;
      width: 100%;
      top: 90px;
      height: 40px;
      color: #FFFFFF;
      font-weight: 500;
      background-color: rgba(0, 0, 0, 0.4);
      border-bottom-left-radius: 8px;
      border-bottom-right-radius: 8px;
      cursor: pointer;
      .el-progress--line{
       width: 50px;
      }
      .progress-container{
        display: flex;
        .percent{
          margin-left: 8px;
          font-size: 12px;
        }
      }
    }
    .title{
      margin-top: 15px;
      color: #131B26;
      font-weight: bold;
      font-size: 16px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      text-overflow: ellipsis;
      cursor: pointer;
      &:hover{
        color: #3A8BFF;

      }
    }
    .teacher{
      margin-top: 18px;
      color: #8A8B99;
      font-size: 12px;
    }
  }
}
// 美化滚动条
.course-list {
  &::-webkit-scrollbar {
    width: 8px; /* 滚动条宽度 */
  }
  &::-webkit-scrollbar-thumb {
    background: #DADFE5; /* 滚动条滑块颜色 */
    border-radius: 3px;
  }
  &::-webkit-scrollbar-track {
    background: #FFFFFF; /* 滚动条轨道颜色 */
  }
}

</style>