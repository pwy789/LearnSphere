<script setup lang="ts">
import { LayForm,LayFormItem,LayInput,
  LayCascader,
  LayButton,LayRipple,LayAutocomplete,
  layer, 
  } from '@layui/layui-vue';
import {SearchIcon,FontsClearIcon} from '@layui/icons-vue'
import {  onMounted, ref, watch } from 'vue';
import { getAllCategoryAPI } from '@/apis/Category';
import { getCourseListAPI,setCourseRejectAPI,setCoursePassAPI } from '@/apis/Course';
import {getTeacherByNameAPI} from '@/apis/User';
import type {  CourseTeacherOutline } from '@/types/Course';
import type { TeacherInfo } from '@/types/User';
import {  ElMessageBox } from 'element-plus';
import { Empty, Modal } from 'ant-design-vue';
const simpleImage=Empty.PRESENTED_IMAGE_SIMPLE
// 条件搜索表单
const searchForm=ref({
  name:'',
  category:[],
  teacherName:'',
  page:1,
  pageSize:12,
  total:0
})
// 控制查看课程详情dialog的显示与隐藏
const dialogVisible=ref(false)

// 选中的老师
const teacherActiveId=ref('')
// 存储课程搜索结果
const courseList=ref<CourseTeacherOutline[]>([])
// 记录搜索出来的老师结果集
const teacherList=ref<TeacherInfo[]>([])
// 记录当前选中的课程
const courseActive=ref<CourseTeacherOutline>()
const paramName=ref('')
// 获取搜索结果
const getSearchData=async ()=>{
  if(!searchForm.value.teacherName) teacherActiveId.value=''
  if(searchForm.value.teacherName&&teacherList.value.length&&teacherList.value.findIndex(t=>t.name===searchForm.value.teacherName)===-1){
 teacherActiveId.value=''
 return layer.msg('找不到该教师',{icon:5,time:1500})
  }
 const res= await getCourseListAPI(
    {name:paramName.value,page:searchForm.value.page,
      pageSize:searchForm.value.pageSize,subCategoryId:searchForm.value.category?searchForm.value.category[1]:'',
    teacherId:teacherActiveId.value,status:1})
    courseList.value=res.data.data.data
    searchForm.value.total=res.data.data.total
}
// 分类数据
const categoryData=ref<categoryOptions[]>([])
interface categoryOptions{
  value:string,
  label:string,
  children?:categoryOptions[]
}

onMounted( async ()=>{
  // 获取分类数据
  const Categoryres= await getAllCategoryAPI()
   categoryData.value=Categoryres.data.data.map(item=>{
     return {
       value:item.mainId,
       label:item.mainName,
       children:item.subs.map(subItem=>{
         return {
           value:subItem.subId,
           label:subItem.subName
         }
       })
     }
   })
  //  获取课程数据
  await getSearchData()
})

// 清空表单
const clearForm=()=>{
  searchForm.value.name=''
  searchForm.value.category=[]
  searchForm.value.teacherName=''
}
// 页码变化时触发
const handlerPageChange=(nowPage:number)=>{
  searchForm.value.page=nowPage 
  getSearchData()
}
// 搜索
const search=()=>{
  searchForm.value.page=1
  paramName.value=searchForm.value.name
  getSearchData()
}
watch(()=>searchForm.value.name,(newVal)=>{
  if(!newVal){
    paramName.value=''

    
  }
})
// 输入老师名称时触发
const fetchSuggestions=()=>{
 return new Promise(async (resolve)=>{
  const res= await getTeacherByNameAPI(searchForm.value.teacherName)
  if(res.data.data.length)  teacherList.value=res.data.data

 const list= res.data.data.map(item=>{
    return {
      value:item.name,
      teacherId:item.id
    }
  })
  resolve(list)
 })
  
}
// 选中了某个老师时触发
const onSelectTeacher=(e:{value:string,teacherId:string})=>{
  teacherActiveId.value=e.teacherId
}
// 查看课程详情
const getDetail=(courseId:string)=>{
  dialogVisible.value=true
  courseActive.value=courseList.value.find(item=>item.id===courseId)
  
}
// 根据子分类ID获取分类名称
const getCategoryName = (mainCategoryId:string,subCategoryId: string) => {
  
 const mainCategpry= categoryData.value.find(m=>m.value===mainCategoryId)!.label
 const subCategory= categoryData.value.find(m=>m.value===mainCategoryId)!.children?.find(s=>s.value===subCategoryId)?.label
 return `${mainCategpry}/${subCategory}`
};
// 课程播放
const play=()=>{
  const secondsToGo=ref(5)

 const model= Modal.confirm({
    title:'温馨提示',
    content:()=>`课程将在${secondsToGo.value}秒后播放`,
    cancelText:'取消',
    okText:'立即播放',
    zIndex:9999,
    onCancel:()=>{
      clearInterval(timer)
    },
    onOk(){
     clearInterval(timer)
      window.open(`/coursePlay/${courseActive.value?.id}`,'_blank')
    },
  })
 const timer= setInterval(()=>{
  if(secondsToGo.value<=0){
 clearInterval(timer)
    window.open(`/coursePlay/${courseActive.value?.id}`,'_blank')
 model.destroy()
 return
  }
 secondsToGo.value-=1
  },1000)

}
// 通过审核
const pass= async ()=>{
  try{
     await ElMessageBox.confirm('是否确定通过审核','温馨提示',{
    confirmButtonText:'确定',
    cancelButtonText:'取消',
    type:'warning'
  })
await setCoursePassAPI(courseActive.value!.id)
 dialogVisible.value=false
 await getSearchData()
  }catch{
    return
  }
  
}
// 审核不通过
const reject=async ()=>{
  let inp:{value:string}
  try{
inp = await ElMessageBox.prompt('请输入不通过原因','审核不通过',{
  confirmButtonText:'确定',
  cancelButtonText:'取消',
  inputPattern:/^.+$/,
  inputErrorMessage:'审核不通过原因不能为空！'
})
  }catch{
 return
  }
 await setCourseRejectAPI(courseActive.value!.id,inp.value)
//  关闭课程详情dialog
 dialogVisible.value=false
//  获取新的课程列表
 await getSearchData()
 
}


</script>
<template>
  <!-- 搜索表单部分 -->
<LayForm  mode="inline" pane class="form">
<LayFormItem label="课程名称">
  <lay-input placeholder="请输入课程名称" v-model="searchForm.name"></lay-input>
</LayFormItem>
<LayFormItem label="课程分类">
<LayCascader :options="categoryData" v-model="searchForm.category" allow-clear></LayCascader>
</LayFormItem>
<LayFormItem label="教师">

 <lay-autocomplete allow-clear  @select="onSelectTeacher" v-model="searchForm.teacherName" :fetchSuggestions="fetchSuggestions" placeholder="请输入教师名称"></lay-autocomplete>
</LayFormItem>
<LayFormItem label="操作">
  <LayRipple>
   <lay-button @click="search" type="primary" class="operate-btn"><SearchIcon></SearchIcon> 搜索</lay-button>
  </LayRipple>
   <LayRipple>
     <lay-button class="operate-btn" @click="clearForm"><FontsClearIcon></FontsClearIcon> 清空</lay-button>
   </LayRipple>
  
</LayFormItem>
</LayForm>
<!-- 装载待审核课程卡片容器 -->
 <ul class="course-container" v-if="courseList.length">
    <li v-for="item in courseList" :key="item.id" @click="getDetail(item.id)">
          <img :src="item.coverUrl">
            <div class="info">
            <!-- 课程名 -->
            <p class="name">{{item.name}}</p>
            <!-- 学校 -->
            <p class="school">{{item.teacherInfo.school}}</p>
            <!-- 教师 -->
            <p class="teacher">{{item.teacherInfo.name}}</p>
            <!-- 价格与购买人数 -->
            <div class="price-person">
              <p class="price">￥{{item.price?item.price:'免费'}}</p>
            </div>
            </div>
         </li>
 </ul>
 <!-- 空状态 -->
    <a-empty :image="simpleImage" description="暂无待审核课程"/>
<!-- 分页 -->
   <a-pagination @change="handlerPageChange" v-model:pageSize="searchForm.pageSize"  :total="searchForm.total" :current="searchForm.page" show-less-items show-quick-jumper class="pagination"/>
<!-- 查看课程详情dialog -->
<el-dialog
  v-model="dialogVisible"
  :title="courseActive?.name || '课程详情'"
  width="60%"
  top="5vh"
  class="course-detail-dialog"
>
  <div class="course-detail-container">
    <!-- 封面图片 -->
    <div class="cover-section">
      <img 
        :src="courseActive?.coverUrl" 
        alt="课程封面" 
        class="cover-image"
      >
    </div>
    
    <!-- 基本信息 -->
    <div class="basic-info">
      <div class="info-item">
        <span class="label">授课教师：</span>
        <span class="value">{{ courseActive?.teacherInfo.name }}</span>
      </div>
      <div class="info-item">
        <span class="label">所属学校：</span>
        <span class="value">{{ courseActive?.teacherInfo.school }}</span>
      </div>
      <div class="info-item">
        <span class="label">课程分类：</span>
        <span class="value">{{ getCategoryName(courseActive!.mainCategoryId,courseActive!.subCategoryId) }}</span>
      </div>
      <div class="info-item">
        <span class="label">课程价格：</span>
        <span class="value">
          {{ courseActive?.price===null? '免费' : `¥${courseActive?.price}` }}
        </span>
      </div>
      <div class="info-item">
        <span class="label">开课时间：</span>
        <span class="value">{{ courseActive?.startTime.replace('T',' ') }}</span>
      </div>
      <div class="info-item">
        <span class="label">课程状态：</span>
        <span class="value" >
         审核中
        </span>
      </div>
    </div>
    
    <!-- 课程概述 -->
    <div class="section">
      <h3> 课程概述</h3>
      <div class="content">{{ courseActive?.overview }}</div>
    </div>
    
    <!-- 预备知识 -->
    <div class="section">
      <h3> 预备知识</h3>
      <div class="content">{{ courseActive?.preKnowledge }}</div>
    </div>
    <!-- 课程大纲信息 -->
     <div class="section">
         <h3> 课程大纲</h3>
         <div class="outline-content">
    <div v-if="courseActive?.outline?.length" class="outline-container">
      <div v-for="chapter in courseActive.outline" :key="chapter.chapterId" class="chapter">
        <div class="chapter-title">
          <i class="el-icon-folder-opened"></i>
          {{ chapter.chapterTitle }}
        </div>
        <div v-for="section in chapter.sections" :key="section.sectionId" class="section-item">
          <div class="section-title">
            <i class="el-icon-document"></i>
            {{ section.sectionTitle }}
          </div>
          <div v-if="section.videoName" class="video-item">
            <i class="el-icon-video-play"></i>
            {{ section.videoName }}
          </div>
        </div>
      </div>
    </div>
    <div v-else class="empty-outline">
      暂无大纲信息
    </div>
  </div>
     </div>
  </div>
  
  <template #footer>
    <el-button type="primary" @click="play">课程预览</el-button>
    <el-button type="success" @click="pass">通过</el-button>
    <el-button type="danger" @click="reject">不通过</el-button>
    <el-button @click="dialogVisible = false">关闭</el-button>
  </template>
</el-dialog>
<!-- 审核不通过MessageBox -->
</template>



<style scoped lang="less">
// 搜索表单部分
.form{
  padding: 10px;
}
// 搜索清空按钮
.operate-btn{
  margin-right: 10px;
}
// 待审核课程容器
.course-container{
     padding: 20px;
    display: grid;
    grid-template-columns: repeat(6,1fr);
    gap: 15px;
     li{
      transition: all 0.4s;
      cursor: pointer;
      overflow: hidden;
      border-radius: 8px;
      height: 250px;
      background-color:  #FFFFFF;
      img{
        width: 100%;
        height: 50%;
      }
      .info{
        padding: 10px;
         .name{
        font-weight: bold;
        font-family: PingFangSC-Medium, PingFangSC;
        color: #333333;
         white-space: nowrap;
      }
      .school{
       margin-top: 6px;
      color: #666;
      font-size: 12px;
      line-height: 12px;
      white-space: nowrap;
      }
      .teacher{
        margin-top: 8px;
        color: #999;
        font-size: 12px;
        line-height: 12px;
        white-space: nowrap;
      }
      .price-person{
        margin-top: 20px;
        display: flex;
        justify-content: space-between;
        align-items: flex-end;
        .price{
          color: #FF7A3E;
          font-size: 20px;
        }
        .person{
         color: #999999;
         font-size: 12px;
        }
      }
      }
      &:hover{
        transform:  translateY(-10px);
        box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1),  /* 底部阴影 */
              0 2px 4px -1px rgba(0, 0, 0, 0.06);   /* 左右阴影 */
      }
    }
}
// 分页
.pagination{
  position: absolute;
  bottom: 100px;
  left: 50%;
  transform: translateX(-50%);

}
// 课程详情dialog
/* 课程详情弹窗 */
.course-detail-dialog {
  border-radius: 12px;
}

.course-detail-container {
  max-height: 65vh;
  overflow-y: auto;
  padding: 0 10px;
}

.cover-section {
  margin-bottom: 20px;
  text-align: center;
}

.cover-image {
  max-width: 100%;
  max-height: 250px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.basic-info {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 20px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.info-item {
  display: flex;
  align-items: center;
}

.label {
  font-weight: 500;
  color: #5a5e66;
  min-width: 80px;
  margin-right: 8px;
}

.value {
  color: #333333;
  word-break: break-word;
}

.section {
  margin-bottom: 24px;
  padding: 0 8px;
}

.section h3 {
  color: #409eff;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px dashed #ebeef5;
  display: flex;
  align-items: center;
}

.section h3 i {
  margin-right: 8px;
  font-size: 18px;
}

.content {
  line-height: 1.7;
  color: #606266;
  white-space: pre-line;
  text-align: justify;
}
.outline-content {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 10px;
}

.outline-container {
  .chapter {
    margin-bottom: 16px;
    &:last-child {
      margin-bottom: 0;
    }
    
    .chapter-title {
      font-weight: 600;
      color: #409eff;
      padding: 8px 12px;
      background-color: #f5f7fa;
      border-radius: 4px;
      display: flex;
      align-items: center;
      
      i {
        margin-right: 8px;
        font-size: 16px;
      }
    }
    
    .section-item {
      margin-left: 24px;
      margin-top: 10px;
      padding-left: 12px;
      border-left: 2px dashed #e4e7ed;
      
      .section-title {
        color: #606266;
        padding: 6px 8px;
        display: flex;
        align-items: center;
        
        i {
          margin-right: 8px;
          color: #67c23a;
          font-size: 14px;
        }
      }
      
      .video-item {
        margin-left: 24px;
        padding: 4px 8px;
        color: #909399;
        font-size: 13px;
        display: flex;
        align-items: center;
        
        i {
          margin-right: 6px;
          color: #f56c6c;
          font-size: 12px;
        }
      }
    }
  }
}

.empty-outline {
  text-align: center;
  color: #909399;
  padding: 20px;
}

/* 滚动条美化 */
.course-detail-container::-webkit-scrollbar {
  width: 6px;
}

.course-detail-container::-webkit-scrollbar-thumb {
  background-color: rgba(144, 147, 153, 0.3);
  border-radius: 3px;
}

.course-detail-container::-webkit-scrollbar-track {
  background: rgba(144, 147, 153, 0.08);
}
</style>