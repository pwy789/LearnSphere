<script setup lang="ts">
import { LayForm,LayFormItem,LayInput,
  LayCascader,LaySelect,LayAutocomplete,
  LayButton,LayRipple,LaySelectOption } from '@layui/layui-vue';
import {SearchIcon,FontsClearIcon} from '@layui/icons-vue'
import { getAllCategoryAPI } from '@/apis/Category';
import {getCourseListAPI} from '@/apis/Course';
import { onMounted, ref, watch } from 'vue';
import { getTeacherByNameAPI } from '@/apis/User';
import type { TeacherInfo } from '@/types/User';
import type {  CourseTeacherOutline, SearchCourseConditon } from '@/types/Course';
import { ElDialog, ElCollapse, ElCollapseItem, } from 'element-plus'
import type { SorterResult } from 'ant-design-vue/es/table/interface';
// 课程副本信息
const courseCopy=ref<CourseTeacherOutline[]>([])
// 控制表格的加载情况
const tableLoading=ref(false)
const paramName=ref('') //这个属性是真正进行查询的参数
// 条件搜索表单
const searchForm=ref({
  name:'',
  category:[],
  teacherName:'',
  teachedId:'',
  status:'0',
  page:1,
  pageSize:10,
  total:0,
  field:'', //排序字段
  order:'' //排序规则
})
// 分页数据项配置
const pageSizeOptions=ref<string[]>(['5','10','20','30'])
// 表格列
const tableColumns=[

  {title:'课程名称',dataIndex:'name',width:200,fixed:'left'},
  {title:'课程封面',dataIndex:'coverUrl',width:150},
  {title:'课程主分类',dataIndex:'mainCategory',width:150},
  {title:'课程子分类',dataIndex:'subCategory',width:150},
  {title:'教师名称',dataIndex:'teacherName',width:120},
  {title:'课程状态',dataIndex:'status',width:120},
  {title:'价格',dataIndex:'price',width:100},
  {title:'开课时间',dataIndex:'startTime',width:120,sorter:true},
  {title:'创建时间',dataIndex:'createTime',width:120,sorter:true},
  {title:'更新时间',dataIndex:'updateTime',width:120,sorter:true},
  {title:'操作',dataIndex:'operate',width:250,fixed:'right'}
]
interface TableColumns{
  id:string,
  name:string,
  coverUrl:string,
  mainCategory:string,
  subCategory:string,
  teacherName:string,
  status:string,
  price:string,
  startTime:string,
  createTime:string,
  updateTime:string,
  
}
// 表格数据源
const dataSource=ref<TableColumns[]>([])
// 教师数据
const teacherList=ref<TeacherInfo[]>([])
// 分类数据
const categoryData=ref<categoryOptions[]>([])
interface categoryOptions{
  value:string,
  label:string,
  children?:categoryOptions[]
}
const courseStatusEnums=[
  {
    name:'审核中',
    code:1
  },
  {
    name:'审核未通过',
    code:2
  },
  {
    name:'待发布',
    code:3
  },
  {
    name:'已发布',
    code:4
  }
]
// 获取课程数据
const getCourseList=async ()=>{
  tableLoading.value=true
    const condition:SearchCourseConditon={
     name:paramName.value,
     subCategoryId:searchForm.value.category?searchForm.value.category[1]:'',
     teacherId:searchForm.value.teachedId.toString(),
     status:Number(searchForm.value.status),
     page:searchForm.value.page,
     pageSize:searchForm.value.pageSize,
     field:searchForm.value.field,
     sort:searchForm.value.order as 'asc'|'desc'
  }
  const res=  await getCourseListAPI(condition)
  courseCopy.value=res.data.data.data
  dataSource.value=res.data.data.data.map(item => {
    return {
      id:item.id,
      name:item.name,
      coverUrl:item.coverUrl,
      mainCategory:categoryData.value.find(v=>v.value===item.mainCategoryId)!.label,
      subCategory:categoryData.value.find(v=>v.value===item.mainCategoryId)!.children!.find(s=>s.value===item.subCategoryId)!.label,
      teacherName:item.teacherInfo.name,
      status:courseStatusEnums.find(v=>v.code===item.status)!.name,
      price:item.price===null?'免费':'￥'+item.price,
      startTime:item.startTime.replace('T',' '),
      createTime:item.createTime.replace('T',' '),
      updateTime:item.updateTime.replace('T',' ')

    }
  })
  tableLoading.value=false
 searchForm.value.total=res.data.data.total
  
  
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
 await getCourseList()
})
// 搜索
const search=()=>{
  
  if(searchForm.value.teachedId&&teacherList.value.length&&
  teacherList.value.findIndex(t=>t.name===searchForm.value.teacherName)===-1) searchForm.value.teachedId=''
  searchForm.value.page=1
  paramName.value=searchForm.value.name
  getCourseList()
  
}
watch(()=>searchForm.value.name,(newVal)=>{
  if(!newVal){
    paramName.value=''
  
    
  }
})
// 清空表单
const clearForm=()=>{
  searchForm.value.name=''
  searchForm.value.category=[]
  searchForm.value.teacherName=''
  searchForm.value.status=''
  searchForm.value.teachedId=''
}
// 输入老师名称时触发
const fetchSuggestions=()=>{
 return new Promise(async (resolve)=>{
  const res= await getTeacherByNameAPI(searchForm.value.teacherName)
  if(res.data.data.length)  teacherList.value=res.data.data
 const list= res.data.data.map(item=>{
    return {
      value:item.name,
      teacherId:item.id.toString()
    }
  })
  resolve(list)
 })
  
}
// 选中了某一老师时触发
const onSelectTeacher=(e:{value:string,teacherId:string})=>{
  searchForm.value.teachedId=e.teacherId
}
// 页码变化时触发
const handlerPageChange=(page:number)=>{
searchForm.value.page=page
getCourseList()
}
// pageSize变化时触发
const handlerPageSizeChange=(_:number,pageSize:number)=>{
 searchForm.value.pageSize=pageSize
 getCourseList()

}
const detailVisible = ref(false)
const currentCourse = ref<CourseTeacherOutline >()
const activeTab = ref('basic') // 当前激活的标签页
const activeCollapseItems = ref<string[]>([]) // 当前展开的大纲章节

// 修改原有的getDetail方法
const getDetail = (id: string) => {
  const course = courseCopy.value.find(item => item.id === id)
  if (course) {
    currentCourse.value = course
    // 初始化大纲章节的展开状态
    if (currentCourse.value.outline) {
      currentCourse.value.outline.forEach(chapter => {
        chapter.isExpand = false // 默认全部折叠
      })
    }
    activeTab.value = 'basic' // 重置为基本信息标签页
    detailVisible.value = true
  }
}
// 下架
/* const stopSales=async (id:string)=>{
  try{
 await ElMessageBox.confirm('下架后,网站将不再展示该课程','您确认下架吗',{cancelButtonText:'取消',confirmButtonText:'确认',type:'warning'})
  await setCourseStopSaleAPI(id)
  
  getCourseList()
  }catch{
  return
  }
} */
// 获取分类名称的方法
const getCategoryName = (id: string, isMain: boolean = true) => {
  if (isMain) {
    return categoryData.value.find(item => item.value === id)?.label || ''
  } else {
    const mainCategoryId = currentCourse.value?.mainCategoryId
    const mainCategory = categoryData.value.find(item => item.value === mainCategoryId)
    return mainCategory?.children?.find(item => item.value === id)?.label || ''
  }
}
// 处理排序
const handlerSort=(_:any,__:any,sorter:SorterResult<TableColumns>)=>{
  if(sorter.order){
    const sort=sorter.order.toString().substring(0,sorter.order.indexOf('end'))
    searchForm.value.field=sorter.field!.toString()
  searchForm.value.order=sort
   getCourseList()
  }
}
</script>
<template>
  <!-- 搜索表单区域 -->
  <LayForm  mode="inline" pane class="form">
<LayFormItem label="课程名称" inlineWidth="300px" >
  <lay-input placeholder="请输入课程名称" v-model="searchForm.name"></lay-input>
</LayFormItem>
<LayFormItem label="课程分类">
<LayCascader :options="categoryData" v-model="searchForm.category" allow-clear></LayCascader>
</LayFormItem>
<LayFormItem label="教师">
<lay-autocomplete allow-clear  @select="onSelectTeacher" v-model="searchForm.teacherName" :fetchSuggestions="fetchSuggestions" placeholder="请输入教师名称"></lay-autocomplete>
</LayFormItem>
<LayFormItem label="课程状态">
  <LaySelect v-model="searchForm.status" allow-clear>
    <lay-select-option label="审核不通过" :value="2"></lay-select-option>
    <lay-select-option label="审核中" :value="1"></lay-select-option>
    <lay-select-option label="待发布" :value="3"></lay-select-option>
    <lay-select-option label="已发布" :value="4"></lay-select-option>
  </LaySelect>
</LayFormItem>
<!-- 操作台 -->
<div class="operate">
 <LayRipple>
   <lay-button @click="search" type="primary" class="operate-btn"><SearchIcon></SearchIcon> 搜索</lay-button>
  </LayRipple>
   <LayRipple>
     <lay-button class="operate-btn" @click="clearForm"><FontsClearIcon></FontsClearIcon> 清空</lay-button>
   </LayRipple>
</div>
 

</LayForm>
<!-- 表格区域 -->
 <a-table @change="handlerSort" :columns="tableColumns" :dataSource="dataSource" :scroll="{y:580}" :pagination="false" class="table-box" bordered :loading="tableLoading">
   <template #bodyCell="{column,record}">
    <template v-if="column.dataIndex==='operate'">
           <el-button type="primary" @click="getDetail(record.id)">详情</el-button>
           <!-- <el-button type="danger" @click="stopSales(record.id)" v-if="record.status==='已发布'">下架</el-button> -->
            
             <a :href="`/coursePlay/${record.id}`" target="_blank" class="play">预览</a>
    </template>

    <template v-else-if="column.dataIndex==='coverUrl'"><img :src="record.coverUrl" alt="课程封面" class="cover-image"></template>
   </template>
 </a-table>
<!-- 分页 -->
 <a-pagination v-model:current="searchForm.page" 
 :page-size-options="pageSizeOptions" show-size-changer @showSizeChange="handlerPageSizeChange"
 :total="searchForm.total" show-quick-jumper :page-size="searchForm.pageSize"
 class="pagination" @change="handlerPageChange"/>
<el-dialog 
    v-model="detailVisible" 
    title="课程详情" 
    width="90%"
    top="5vh"
    class="course-detail-dialog"
    :fullscreen="false">
    <div v-if="currentCourse" class="course-detail-container">
      <el-tabs v-model="activeTab" type="card" class="detail-tabs">
        <!-- 基本信息标签页 -->
        <el-tab-pane label="基本信息" name="basic">
          <div class="basic-info-grid">
            <div class="info-item">
              <span class="label">课程名称：</span>
              <span class="value">{{ currentCourse.name }}</span>
            </div>
            <div class="info-item">
              <span class="label">主分类：</span>
              <span class="value">{{ getCategoryName(currentCourse.mainCategoryId) }}</span>
            </div>
            <div class="info-item">
              <span class="label">子分类：</span>
              <span class="value">{{ getCategoryName(currentCourse.subCategoryId, false) }}</span>
            </div>
            <div class="info-item">
              <span class="label">授课老师：</span>
              <span class="value">{{ currentCourse.teacherInfo.name }}</span>
            </div>
            <div class="info-item">
              <span class="label">所属学校：</span>
              <span class="value">{{ currentCourse.teacherInfo.school }}</span>
            </div>
            <div class="info-item">
              <span class="label">课程价格：</span>
              <span class="value">{{ currentCourse.price === null ? '免费' : `￥${currentCourse.price}` }}</span>
            </div>
            <div class="info-item">
              <span class="label">开课时间：</span>
              <span class="value">{{ currentCourse.startTime.replace('T', ' ') }}</span>
            </div>
            <div class="info-item">
              <span class="label">课程状态：</span>
              <span class="value">{{ courseStatusEnums.find(v => v.code === currentCourse!.status)?.name }}</span>
            </div>
            <div class="info-item cover-image-container">
              <span class="label">课程封面：</span>
              <img :src="currentCourse.coverUrl" alt="课程封面" class="cover-image">
            </div>
          </div>
        </el-tab-pane>

        <!-- 课程内容标签页 -->
        <el-tab-pane label="课程内容" name="content">
          <div class="content-section">
            <h3 class="section-title">课程概述</h3>
            <div class="section-content">{{ currentCourse.overview }}</div>
          </div>
          <div class="content-section">
            <h3 class="section-title">预备知识</h3>
            <div class="section-content">{{ currentCourse.preKnowledge }}</div>
          </div>
        </el-tab-pane>

        <!-- 课程大纲标签页 -->
        <el-tab-pane label="课程大纲" name="outline">
    <div class="outline-container">
      <el-collapse v-model="activeCollapseItems" accordion class="outline-collapse">
        <el-collapse-item 
          v-for="chapter in currentCourse.outline" 
          :key="chapter.chapterId" 
          :title="chapter.chapterTitle" 
          :name="chapter.chapterId">
          <div class="section-list-wrapper">
            <div class="section-list">
              <div v-for="section in chapter.sections" :key="section.sectionId" class="section-item">
                <div class="section-title">{{ section.sectionTitle }}</div>
                <div class="video-name" v-if="section.videoName">
                  <i class="el-icon-video-play"></i> {{ section.videoName }}
                </div>
              </div>
            </div>
          </div>
        </el-collapse-item>
      </el-collapse>
    </div>
  </el-tab-pane>

        <!-- 审核信息标签页 -->
        <el-tab-pane v-if="currentCourse.status === 2 && currentCourse.reason" label="审核信息" name="review">
          <div class="review-section">
            <h3 class="section-title">审核不通过原因</h3>
            <div class="section-content">{{ currentCourse.reason }}</div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </span>
    </template>
  </el-dialog>
</template>



<style scoped lang="less">
.form{
  padding: 10px;
}
.operate{
 padding-bottom: 10px;
 border-bottom: 1px solid #eee;
 button{
  margin-right: 10px;
 }
}
.table-box{
  margin-left: 10px;
  width:1400px;
  .play{
    display: inline-block;
    border-radius: 8px;
    margin-left: 12px;
    background-color: #F4F4F5;
    padding: 4px 18px 8px;
  }
}
// 课程封面图片
.cover-image{
  width: 100%;
  height: 100%;
}
// 分页
.pagination{
  margin-top: 10px;
}
course-detail-dialog {
  :deep(.el-dialog) {
    max-width: 1200px;
    height: 80vh;
    display: flex;
    flex-direction: column;
    
    .el-dialog__body {
      flex: 1;
      overflow: auto;
      padding: 20px;
    }
  }
}
.outline-container {
  height: 100%;
  overflow: hidden;
  position: relative;
}
.course-detail-container {
  height: 100%;
  display: flex;
  flex-direction: column;
  
  .detail-tabs {
    flex: 1;
    display: flex;
    flex-direction: column;
    
    :deep(.el-tabs__content) {
      flex: 1;
      overflow: auto;
    }
   
  }
 
}

.basic-info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
  padding: 10px;
  
  .info-item {
    display: flex;
    align-items: center;
    min-height: 40px;
    
    .label {
      font-weight: bold;
      min-width: 80px;
      color: #606266;
    }
    
    .value {
      flex: 1;
      color: #303133;
    }
  }
  
  .cover-image-container {
    grid-column: span 2;
    align-items: flex-start;
    
    .cover-image {
      width: 200px;
      height: 120px;
      object-fit: cover;
      border-radius: 4px;
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
    }
  }
}

.content-section {
  margin-bottom: 24px;
  
  .section-title {
    margin: 0 0 12px;
    font-size: 16px;
    color: #303133;
    padding-bottom: 8px;
    border-bottom: 1px solid #ebeef5;
  }
  
  .section-content {
    line-height: 1.7;
    color: #606266;
    white-space: pre-line;
    padding: 0 10px;
  }
}

.outline-collapse {
  height: 100%;
  
  :deep(.el-collapse-item__content) {
    padding-bottom: 0;
    max-height: 300px; /* 可根据需要调整 */
    overflow: hidden;
    
    .section-list-wrapper {
      height: 100%;
      overflow-y: auto;
      padding-right: 10px; /* 为自定义滚动条留出空间 */
      
      /* 隐藏默认滚动条 */
      scrollbar-width: none; /* Firefox */
      &::-webkit-scrollbar {
        display: none; /* Chrome/Safari */
      }
      
      /* 自定义滚动效果 */
      &::after {
        content: '';
        position: absolute;
        right: 2px;
        top: 0;
        bottom: 0;
        width: 4px;
        background: rgba(0, 0, 0, 0.05);
        border-radius: 2px;
        opacity: 0;
        transition: opacity 0.3s;
      }
      
      &:hover::after {
        opacity: 1;
      }
    }
  }
}

.section-list {
  padding: 0 10px;
  
  .section-item {
    padding: 10px 15px;
    border-bottom: 1px dashed #ebeef5;
    transition: background-color 0.3s;
    
    &:hover {
      background-color: #f5f7fa;
    }
    
    .section-title {
      font-weight: 500;
      color: #303133;
    }
    
    .video-name {
      font-size: 13px;
      color: #909399;
      margin-top: 5px;
      display: flex;
      align-items: center;
      
      i {
        margin-right: 5px;
      }
    }
  }
}

.review-section {
  padding: 10px;
  
  .section-content {
    background-color: #fef0f0;
    color: #f56c6c;
    padding: 15px;
    border-radius: 4px;
    line-height: 1.7;
    white-space: pre-line;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  padding: 10px 20px 0;
  border-top: 1px solid #ebeef5;
}
</style>