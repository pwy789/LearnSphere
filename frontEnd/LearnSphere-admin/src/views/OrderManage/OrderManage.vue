<template>
  <!-- 今日订单数据卡片 -->
   <div class="today-data-card">
     <div class="data-cards">
       <div class="data-card card-order">
         <div class="card-title">今日订单数</div>
         <div class="card-value">{{ todayOrdersData.orderNumber }}</div>
       </div>
       <div class="data-card card-deal">
         <div class="card-title">已成交订单数</div>
         <div class="card-value">{{ todayOrdersData.CompletedOrders }}</div>
       </div>
       <div class="data-card card-income">
         <div class="card-title">今日收益</div>
         <div class="card-value">¥{{ todayOrdersData.total?todayOrdersData.total.toFixed(2):"0.00" }}</div>
       </div>
     </div>
   </div>
  <!-- 搜索表单 -->
  <div class="search-form">
    <el-form inline>
      <!-- 选择课程分类 -->
      <el-form-item label="课程分类">
        <el-tree-select clearable
         @change="handleCategoryChange"
          v-model="queryParams.condition.subCategoryId"
           placeholder="请选择课程分类" :data="CategoryTreeData"
            style="width: 240px" :render-after-expand="false" >
        </el-tree-select>
      </el-form-item>
      <!-- 选择课程 -->
      <el-form-item label="课程">
        <el-select @change="searchOrders" clearable v-model="queryParams.condition.courseId" placeholder="请选择课程" style="width: 240px">
          <el-option v-for="item in courseOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
        </el-select>
      </el-form-item> 
      <!-- 订单状态 -->
       <el-form-item label="订单状态">
        <el-select @change="searchOrders" clearable v-model="queryParams.condition.status" placeholder="请选择订单状态" style="width: 160px">
          <el-option v-for="item in orderStatusOptions" :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>
       </el-form-item>
      <!-- 订单创建时间 -->
       <el-form-item label="创建时间">
      <el-date-picker
        v-model="orderCreateDateSelect"
        value-format="YYYY-MM-DD"
        type="daterange"
        range-separator="到"
        start-placeholder="开始时间"
        end-placeholder="结束时间"
        @change="searchOrders"
      />  
       </el-form-item> 
      <!-- 学生账号 -->
       <el-form-item label="学生账号">
        <el-input clearable placeholder="请输入学生账号" v-model="studentAccountInput"></el-input>
       </el-form-item>
      <!-- 查询 -->
       <el-form-item>
        <el-button type="primary" @click="query">查询</el-button>
        <el-button @click="clear">清空</el-button>
       </el-form-item> 
    </el-form>
  </div>
  <!-- 表格 -->
  <div class="order-table" style="width: 100%;">
    <el-table  v-loading="tableLoading" border :data="orderList" stripe  style="width: 1450px" max-height="550">
      
       <el-table-column label="订单号" fixed prop="orderNo"  width="280"/>
       <el-table-column label="学生账号" prop="studentPhone" width="120"/>
       <el-table-column label="学生昵称" prop="studentNickname" width="180" />
       <el-table-column label="课程" prop="courseName" width="280"/>
       <el-table-column label="价格" prop="price" align="center"/>
       <el-table-column label="支付方式"  align="center" width="85">
        <template #default="scope">
          <el-tag v-if="scope.row.payWay===0">支付宝</el-tag>
          <el-tag v-else-if="scope.row.payWay===1" type="success">微信</el-tag>
        </template>
       </el-table-column>
       <el-table-column label="订单状态" prop="status" align="center" width="85">
        <template #default="scope">
          <el-tag v-if="scope.row.status===0" type="warning">待支付</el-tag>
          <el-tag v-else-if="scope.row.status===1" type="success">已支付</el-tag>
          <el-tag v-else-if="scope.row.status===2" type="danger">已取消</el-tag>
          <el-tag v-else-if="scope.row.status===3" type="danger">已退款</el-tag>
        </template>
       </el-table-column>
       <el-table-column label="创建时间" prop="createTime"  width="160">
        <template #default="scope">
          <span>{{scope.row.createTime.replace('T',' ')}}</span>
        </template>
       </el-table-column>
       <el-table-column label="支付时间" prop="payTime"  width="160">
         <template #default="scope">
          <span>{{scope.row.payTime?scope.row.payTime.replace('T',' '):""}}</span>
        </template>
       </el-table-column>
       <el-table-column label="退款时间" prop="refundTime"  width="160">
             <template #default="scope">
          <span>{{scope.row.refundTime?scope.row.refundTime.replace('T',' '):""}}</span>
        </template>
       </el-table-column>
       <el-table-column label="退款原因" prop="refundReason" width="160">
        <template #default="scope">
          <span style="color: #cb2f25;">{{ scope.row.refundReason }}</span>
        </template>
       </el-table-column>
       <el-table-column label="操作" fixed="right" prop="operation" width="250">
        <template #default="scope">
          <div class="table-operation">
         <el-button type="info" @click="cancelOrder(scope.row.id)" v-if="scope.row.status===0">取消</el-button>
          <el-button  @click="refundOrder(scope.row.id)" v-if="scope.row.status===1">退款</el-button>
              <el-button type="danger" @click="deleteOrder(scope.row.id)">删除</el-button>
          </div>
 
        </template>
       </el-table-column>     
    </el-table>
  </div> 
  <!-- 分页 -->
   <div class="pagination">
    <el-pagination background layout="sizes,prev, pager, next" 
    :total="queryParams.total" :page-sizes="[5, 10, 20]"
     @size-change="searchOrders"
     @current-change="searchOrders"
     v-model:current-page="queryParams.page"
     v-model:page-size="queryParams.pageSize" 
      />
   </div>

</template>

<script setup lang="ts">
import { getAllCategoryAPI } from '@/apis/Category';
import {getCourseListBySubCategoryAPI} from '@/apis/Course';
import { cancelOrderAPI, deleteOrderAPI, getTodayOrderAPI, queryOrderListAPI, refundOrderAPI } from '@/apis/Orders';
import {  type OrderManageType } from '@/types/Order';
import {  ElMessage, ElMessageBox } from 'element-plus';
import { onMounted, reactive, ref } from 'vue';
const tableLoading=ref(false)
//课程分类树类型
interface categoryTreeType{
  value:string,
  label:string,
  children?:categoryTreeType[]
}
 //订单状态options
const orderStatusOptions=[
  {value:'0',label:'待支付'},
  {value:'1',label:'已支付'},
  {value:'2',label:'已取消'},
  {value:'3',label:'已退款'},
]
//课程分类树数据
const CategoryTreeData=ref<categoryTreeType[]>([])
//课程选项数据
const courseOptions=ref<{value:string,label:string}[]>([])
//输入的学生账号
const studentAccountInput=ref('')
//选中的订单日期
const orderCreateDateSelect=ref([])
//今日订单卡片数据类型
interface TodayOrdersCardDataType{
  orderNumber:number,
  CompletedOrders:number,
  total:number
}
const todayOrdersData=reactive<TodayOrdersCardDataType>({
  orderNumber:0,
  CompletedOrders:0,
  total:0
})
//查询参数
 interface QueryParamsType{
  page:number,
  pageSize:number,
  condition:{
     subCategoryId?:string,
     courseId?:string,
     status?:string,
     startTime?:string,
     endTime?:string,
     studentPhone?:string
  },
  total:number
}
const queryParams=ref<QueryParamsType>({
  page:1,
  pageSize:10,
  condition:{
    status:undefined,
    startTime:undefined,
    endTime:undefined,
    subCategoryId:undefined,
    courseId:undefined,
    studentPhone:undefined
  },
  total:0
})
//表格数据
const orderList=ref<OrderManageType[]>([])
onMounted(()=>{
 renderCourseCategoryTree()
 searchOrders()
 renderTodayOrdersData()
})

//渲染课程分类数
const renderCourseCategoryTree=async()=>{
  const categoryData=await getAllCategoryAPI()
  categoryData.data.data.forEach(item=>{
    CategoryTreeData.value.push({
       value:item.mainId,
       label:item.mainName,
       children:item.subs.map(subItem=>{
         return {
           value:subItem.subId,
           label:subItem.subName
         }
       })
    })
  })
  
}
//渲染今日订单卡片数据
const renderTodayOrdersData=async()=>{
  const res= await getTodayOrderAPI() 
  todayOrdersData.CompletedOrders=res.data.data.CompletedOrders
  todayOrdersData.orderNumber=res.data.data.orderNumber
  todayOrdersData.total=res.data.data.total
}
//查询按钮
const query=()=>{
  queryParams.value.condition.studentPhone= studentAccountInput.value 
  queryParams.value.page=1
 
  searchOrders()
}
//搜索
const searchOrders=async()=>{
  tableLoading.value=true
   if(orderCreateDateSelect.value&&orderCreateDateSelect.value.length>0){
  queryParams.value.condition.startTime=orderCreateDateSelect.value[0]
  queryParams.value.condition.endTime=orderCreateDateSelect.value[1]
  }else{
    queryParams.value.condition.startTime=''
    queryParams.value.condition.endTime=''
  }
 const params={
  page:queryParams.value.page,
  pageSize:queryParams.value.pageSize,
  condition: queryParams.value.condition
 }
 const orderRes= await queryOrderListAPI(params)
 orderList.value=orderRes.data.data.data
 const total=orderRes.data.data.total
queryParams.value.total=total
  tableLoading.value=false
}
//处理树形选择框变化
const handleCategoryChange=async()=>{
 const courseList=await getCourseListBySubCategoryAPI(queryParams.value.condition.subCategoryId!)
 courseOptions.value=courseList.data.data.map(item=>{ 
  return {
    label:item.name,
    value:item.id
  }
 })
 searchOrders()
}
//清空
const clear=()=>{ 
  queryParams.value.page=1
  studentAccountInput.value=''
  queryParams.value.condition={
    status:undefined,
    subCategoryId:undefined,
    courseId:undefined,
    startTime:undefined,
    endTime:undefined,
    studentPhone:undefined
  }
  searchOrders()
}
//删除订单
const deleteOrder=(orderId:string)=>{
  ElMessageBox.confirm('您确认删除该订单吗？','删除后，不可再见',{
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }).then(async()=>{
     await deleteOrderAPI(orderId)
     ElMessage.success('删除成功！')
      searchOrders()
    }).catch(()=>{})
}
//取消订单
const cancelOrder=(orderId:string)=>{ 
    ElMessageBox.confirm('您确认取消该订单吗？','取消后，订单无效',{
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }).then(async()=>{
     await cancelOrderAPI(orderId)
     ElMessage.success('取消成功！')
      searchOrders()
       renderTodayOrdersData()
    }).catch(()=>{})
}
//退款订单
const refundOrder=(orderId:string)=>{ 
    ElMessageBox.prompt('退款原因','有效期内的订单可退款',{
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }).then(async(res)=>{
      const reason=res.value
      await refundOrderAPI(orderId,reason)
     ElMessage.success('取消成功！')
      searchOrders()
       renderTodayOrdersData()
    }).catch(()=>{})
}
</script>

<style scoped lang="less">
.today-data-card{
  padding: 0 8px;
 
.data-cards {
  display: flex;
  margin-bottom: 20px;
  justify-content: space-around;
  .data-card {
  width: 450px;
 
  background: #ffffff;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  
  .card-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}

.card-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
}

// 为不同卡片设置颜色
.card-order {
  background: linear-gradient(135deg, #74b9ff, #0984e3);
  color: white;
  border-color: #74b9ff;
  .card-title {
    color: white;
  }
  .card-value {
    color: white;
  }
}

.card-deal {
  background: linear-gradient(135deg, #00b894, #00cec9);
  color: white;
  border-color: #00b894;
  .card-title {
    color: white;
  }
  .card-value {
    color: white;
  }
}

.card-income {
  background: linear-gradient(135deg, #fdcb6e, #e17055);
  color: white;
  border-color: #fdcb6e;
  .card-title {
    color: white;
  }
  .card-value {
    color: white;
  }
}

}
}
.search-form{
  padding:0 10px;
  border: 1px solid #eee ;
}
.table-operation{
  display: flex;
 
}
.pagination{
 margin-top: 10px;
 
}
</style>