<script setup lang="ts">
import { ref,onMounted, computed } from 'vue';
import { getAllMainCategoryAPI,addCategoryAPI,
  addSubCategoryAPI,getCurMainCategorySubCategoryAPI,
delCategoryByIdAPI,delSubCategoryByIdAPI,
updateSubCategoryAPI,updateCategoryAPI
 } from '@/apis/Category';
import type { MainCategory, SubCategory } from '@/types/Category';
import CustomDialog from './components/CusotmDialog.vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {Edit,Delete} from '@element-plus/icons-vue'
const tableLoading=ref(false)
//获取主类数据
const getCategoryList=async()=>{
 const main=await getAllMainCategoryAPI()
 mainCategoryList.value=main.data.data
}
//获取当前主分类下的子分类
const getSubCategoryList=async ()=>{
  tableLoading.value=true
  
 const res=await getCurMainCategorySubCategoryAPI(mainCategoryIdActive.value)
  tableLoading.value=false
 res.data.data.forEach(item=>{
  item.status=item.status===1?'启用':'禁用'
 })
 subCategoryList.value= res.data.data
  
}
onMounted(async()=>{
await getCategoryList()

 
})
//主类dialogRef
const CustomDialogRef=ref()
// dialog模式,为main时则为添加主分类,为sub时则为添加子分类
const dialogMode=ref<'main'|'sub'|'editMain'|'editSub'>('main')
const dialogTitle=computed(()=>{
   const mode = dialogMode.value;
  if (mode === 'main') return '添加主分类';
  if (mode === 'sub') return '添加子分类';
  if (mode === 'editMain') return '编辑主分类';
  if (mode === 'editSub') return '编辑子分类';
  return '';
})
//分类form
const form=ref({
  id:0,
  name:'',
  status:true
})
//选中的主类id
const mainCategoryIdActive = ref();
//主类数据集合
const mainCategoryList = ref<MainCategory[]>([]);
//子分类数据集合
const subCategoryList = ref<SubCategory[]>([]);
const clearForm=()=>{
  form.value={
    id:0,
    name:'',
    status:true
  }
}
//选中某一项主分类时触发
const onMainCategoryActive=(mainCategoryId:number)=>{
 mainCategoryIdActive.value=mainCategoryId
 //加载该主分类下的子分类
 getSubCategoryList()
}
//打开dialog
const openAddMainCategoryDialog=()=>{
  dialogMode.value='main'
  //清除form
 clearForm()
CustomDialogRef.value.openDialog()
}
//添加分类
const confirm=async()=>{
  if(!form.value.name){
    return ElMessage.error('请输入分类名称!')
  }
  // 添加主分类
  if(dialogMode.value==='main'){
//判断分类是否已经存在了
  if(mainCategoryList.value.findIndex(item=>item.name===form.value.name)!==-1) return ElMessage.error('该主分类已经存在')
  //将状态转换为后端要求的数据
const statusRes: 0 | 1 = form.value.status ? 1 : 0;

  //发送请求
  try{
   await addCategoryAPI({name:form.value.name,status:statusRes})
   //获取新的主类数据
     getCategoryList()
  }catch(err:any){
     ElMessage.error(err)
      
  }
  }else if(dialogMode.value==='sub'){
    //添加子分类
    //判断子分类是否已经存在了
     if(subCategoryList.value.findIndex(item=>item.name===form.value.name.trim())!==-1) return ElMessage.error('该子分类已经存在')
      //将状态转换为后端要求的数据
const statusRes: 0 | 1 = form.value.status ? 1 : 0;
  //发送请求
  try{
   await addSubCategoryAPI({name:form.value.name,status:statusRes,categoryId:mainCategoryIdActive.value})
   //获取新的子主类数据,只需要获取当前主类下的子类数据就行了
     getSubCategoryList()
  }catch(err:any){
     ElMessage.error(err)
      
  }
  }else if(dialogMode.value==='editSub'){
    //编辑子分类
      const statusRes=form.value.status?1:0
      try{
         await updateSubCategoryAPI({id:form.value.id,name:form.value.name,status:statusRes,categoryId:mainCategoryIdActive.value})
       getSubCategoryList()
      }catch(err:any){
         ElMessage.error(err)
        
      }
  
  }else{
    //编辑主分类
  const statusRes=form.value.status?1:0
  try{
     await updateCategoryAPI({id:form.value.id,name:form.value.name,status:statusRes})
     //获取新的主类列表
     getCategoryList()
  }catch(err:any){
    ElMessage.error(err)
   
  }
  }
  //关闭dialog
  CustomDialogRef.value.closeDialog()
    
}
//删除选中主的分类
const delCategory=async()=>{
   //如果该主分类已经有子分类了，不允许删除
   if(subCategoryList.value.length) return ElMessage.error('该主分类包含子分类,不允许删除')
   try{
   await ElMessageBox({
    title:'温馨提示',
    message:'您确认要删除该主分类吗？',
    type:'warning',
    cancelButtonText:'取消',
    showCancelButton:true
  })
     await delCategoryByIdAPI(mainCategoryIdActive.value)
     //获取新的主分类列表
     getCategoryList()
  }catch(err:any){
     ElMessage.error(err)
    
  }  
}
//删除选中的子分类
const delSubCategoryById=async (subCategoryId:number)=>{
 
  //如果该子分类包含课程,是不允许删除的,后续完成此逻辑
  try{
   await  ElMessageBox({
    title:'温馨提示',
    message:'您确认要删除该子分类吗?',
    type:'warning',
    cancelButtonText:'取消',
    showCancelButton:true
  })
  await delSubCategoryByIdAPI(subCategoryId)
  //获取新的子分类列表
 getSubCategoryList()
  }catch(err:any){
     ElMessage.error(err)
  } 
}
//编辑主类
const editCategory=()=>{
  if(!mainCategoryIdActive.value) return ElMessage.warning('请先选择要编辑的主类')
  dialogMode.value='editMain'
const category=mainCategoryList.value.find(item=>item.id===mainCategoryIdActive.value)
form.value.id=category!.id
form.value.name=category!.name
form.value.status=category!.status===0?false:true
   //打开dialog
   CustomDialogRef.value.openDialog()
}
//编辑子分类
const editSubCategory=(subCategoryId:number)=>{
   dialogMode.value='editSub'
   //表单赋值
   const subCategory=subCategoryList.value.find(item=>item.id===subCategoryId)
   form.value.name=subCategory!.name
   if(subCategory!.status==='禁用'){
 form.value.status=false
   } else{
    form.value.status=true
   }
   form.value.id=subCategory!.id
   //打开dialog
   CustomDialogRef.value.openDialog()
}
//打开dialog
const openAddSubCategoryDialog=()=>{
  if(!mainCategoryIdActive.value) return ElMessage.warning('请先选择主类')
   dialogMode.value='sub'
   //清除form
 clearForm()
CustomDialogRef.value.openDialog()
}

</script>
<template>
  <div class="category-container">
    <!-- 主分类部分 -->
    <div class="main-category-section">
      <div class="section-header">
        <h2 class="section-title">主分类管理</h2>
        <div class="action-buttons">
          <el-button type="primary" @click="openAddMainCategoryDialog" class="action-btn">
            <i class="el-icon-plus"></i> 添加主分类
          </el-button>
          <el-button type="danger" @click="delCategory" class="action-btn" :disabled="!mainCategoryIdActive">
            <i class="el-icon-delete"></i> 删除
          </el-button>
          <el-button type="warning" @click="editCategory" class="action-btn" :disabled="!mainCategoryIdActive">
            <i class="el-icon-edit"></i> 编辑
          </el-button>
        </div>
      </div>

      <div class="category-list-container">
        <ul class="category-list">
          <li 
            v-for="item in mainCategoryList" 
            :key="item.id"
            class="category-item"
            :class="{
              'active': mainCategoryIdActive === item.id,
              'disabled': item.status === 0,
              'enabled': item.status === 1
            }"
            @dblclick="onMainCategoryActive(item.id)"
          >
            <span class="category-name">{{ item.name }}</span>
            <span class="category-status">
              <el-tag :type="item.status === 1 ? 'success' : 'danger'" size="small">
                {{ item.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </span>
          </li>
        </ul>
      </div>
    </div>

    <!-- 子分类部分 -->
    <div class="sub-category-section">
      <div class="section-header">
        <h2 class="section-title">子分类管理</h2>
        <div class="action-buttons">
          <el-button 
            type="primary" 
            @click="openAddSubCategoryDialog" 
            class="action-btn"
            :disabled="!mainCategoryIdActive"
          >
            <i class="el-icon-plus"></i> 添加子分类
          </el-button>
        </div>
      </div>

      <div class="table-container">
        <el-table 
          :data="subCategoryList" 
          border 
          style="width: 100%" 
          height="calc(100vh - 220px)"
          v-loading="tableLoading"
        >
          <el-table-column prop="name" label="分类名称" width="180" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="scope">
              <el-tag :type="scope.row.status === '启用' ? 'success' : 'danger'">
                {{ scope.row.status }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="scope">
              <el-button 
                type="primary" 
                :icon="Edit" 
                circle 
                size="small"
                @click="editSubCategory(scope.row.id)"
              />
              <el-button 
                type="danger" 
                :icon="Delete" 
                circle 
                size="small"
                @click="delSubCategoryById(scope.row.id)"
              />
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 分类对话框 -->
    <CustomDialog :title="dialogTitle" ref="CustomDialogRef" @confirm="confirm">
      <el-form :model="form" label-width="100px" label-position="left">
        <el-form-item label="分类名称" required>
          <el-input 
            v-model="form.name" 
            placeholder="请输入分类名称"
            clearable
          />
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch 
            v-model="form.status" 
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>
    </CustomDialog>
  </div>
</template>

<style scoped lang="less">
.category-container {
  display: flex;
  height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
  gap: 20px;
  box-sizing: border-box;
}

.main-category-section {
  width: 320px;
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sub-category-section {
  flex: 1;
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.section-header {
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.action-btn {
  padding: 8px 12px;
}

.category-list-container {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.category-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.category-item {
  user-select: none;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  margin-bottom: 8px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #ebeef5;

  &:hover {
    background-color: #f5f7fa;
    transform: translateX(3px);
  }

  &.active {
    background-color: #ecf5ff;
    border-color: #c6e2ff;
    transform: translateX(5px);
    
    .category-name {
      color: #409eff;
      font-weight: 600;
    }
  }

  &.enabled {
    border-left: 3px solid #67c23a;
  }

  &.disabled {
    border-left: 3px solid #f56c6c;
    opacity: 0.7;
  }
}

.category-name {
  font-size: 14px;
  color: #606266;
}

.category-status {
  font-size: 12px;
}

.table-container {
  flex: 1;
  padding: 20px;
}

.el-table {
  border-radius: 8px;
  overflow: hidden;
}

.el-table::before {
  display: none;
}

.el-table /deep/ th {
  background-color: #f5f7fa !important;
  color: #303133;
  font-weight: 600;
}

.el-button--small.is-circle {
  width: 32px;
  height: 32px;
}

.el-tag {
  border-radius: 12px;
  padding: 0 10px;
  height: 24px;
  line-height: 24px;
}
</style>