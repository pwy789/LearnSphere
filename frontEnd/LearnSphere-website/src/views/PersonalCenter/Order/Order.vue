<script setup lang="ts">
import { computed, reactive, ref,onMounted } from 'vue';
import {getMyOrderAPI,batchDeleteOrderAPI,goPayAPI,
  refundOrderAPI,cancelOrderAPI} from '@/apis/Order';
import type { MyOrders } from '@/types/Order';
import { ElMessage, ElMessageBox } from 'element-plus';
import {Check} from '@element-plus/icons-vue'
// 页面样式集合
const styleCtrl=reactive({
  refundDialogVisible:false
})
// 检查订单创建时间是否在2小时内
const isWithinTwoHours = (payTime: string) => {
  if (!payTime) return false; // 无支付时间则不显示
  // 将订单时间（ISO格式）转换为时间戳
  const orderTime = new Date(payTime).getTime();
  // 获取当前时间戳
  const currentTime = new Date().getTime();
  // 计算时间差（毫秒），2小时 = 7200000毫秒
  const timeDiff = currentTime - orderTime;
  
  // 时间差小于等于2小时则返回true
  return timeDiff <= 7200000;
};
// 订单状态集合
const orderStatusList:{name:string,code:0|1|2|3}[]=[
  {name:'待支付',code:0},
  {name:'已支付',code:1},
  {name:'已取消',code:2},
  {name:'已退款',code:3}
]
//支付方式集合
const payWayList:{name:string,code:number}[]=[
  {name:'支付宝',code:0},
  {name:'微信',code:1}
]
//根据code获取支付方式中文
const getPayTypeText=(code:number)=>{
  return payWayList.find(item=>item.code===code)!.name
}
//获取订单数据
const getMyOrders=async()=>{
  try{
const res= await getMyOrderAPI(formOption)
  orderList.value=res.data.data.data
  orderList.value.forEach(v=>{
    v.isChecked=false
    const createTime=v.createTime
    if(createTime) v.createTime=createTime.replace('T',' ')
    const payTime=v.payTime
  if(payTime) v.payTime=payTime.replace('T',' ')
  })
  total.value=res.data.data.total
  }catch{
    return
  }
 
}
onMounted(()=>{
  getMyOrders()
})
 const formOption=reactive({
  condition:{
  status:undefined, //订单状态选择
  startTime:'',//订单创建时间始
  endTime:'',//订单创建时间末
  orderNo:'',//搜索的订单号
  },
  page:1,
  pageSize:10,
 })
 //数据总量
 const total=ref(123)
 // 静态订单数据
const orderList=ref<MyOrders[]>([])
 //重置筛选
 const resetFilter=()=>{
  formOption.condition.status=undefined as any
  formOption.condition.startTime=''
  formOption.condition.endTime=''
  formOption.condition.orderNo=''
 }
 const getStatusClass = (status: number) => {
  switch(status) {
    case 0: return 'status-pending'; // 待支付
    case 1: return 'status-paid';    // 已支付
    case 2: return 'status-cancelled'; // 已取消
    case 3: return 'status-refunded';  // 已退款
    default: return '';
  }
};
// 清除订单号搜索
const clearOrderNo = () => { formOption.condition.orderNo = ''}

const checkAll=computed({
  get(){
    return orderList.value.length > 0 && orderList.value.every(o=>o.isChecked)
  },
  set(value:boolean){
    orderList.value.forEach(v=>v.isChecked=value)
  }
})
// 删除某一行订单记录
const delOne=async(orderId:string)=>{
  try{
await ElMessageBox.confirm('删除数据后不可再查看，是否继续？','温馨提示',{type:'warning'})
 await batchDeleteOrderAPI([orderId])
 getMyOrders()
  }catch{
    return
  }
}
// 批量删除订单数据
const batchDel=async()=>{
  const orderIds=orderList.value.filter(v=>v.isChecked).map(v=>v.id)
  if(orderIds.length===0) return ElMessage.warning('请选择要删除的订单')
  try{
await ElMessageBox.confirm('删除数据后不可再查看，是否继续？','批量删除',{type:'warning'})
 await batchDeleteOrderAPI(orderIds)
 getMyOrders()
  }catch{
    return
  }
}
//当前选中的订单id
const currenOrderId = ref('');
// 退款
const refund=(orderId:string)=>{
  currenOrderId.value=orderId
  //清空退款理由和退款输入框
  refundCtrl.otherReasonText=''
  refundCtrl.selectedReason=''
  styleCtrl.refundDialogVisible=true
}
// 提交退款
const submitRefund=async()=>{
  if(refundCtrl.selectedReason==='other'&&!refundCtrl.otherReasonText) return ElMessage.warning('请填写退款理由')
  let reason:string; //退款原因
  if(refundCtrl.otherReasonText){
    reason=refundCtrl.otherReasonText
  }else{
     const refundValue=refundCtrl.selectedReason
    reason=refundReasons.find(r=>r.value===refundValue)!.label
  }
  const refundParams={
    orderId:currenOrderId.value,
    reason
  }
  try{
 await ElMessageBox.confirm('您确认需要退款吗？(两小时内可退款)','温馨提示',{type:'warning'})
 await refundOrderAPI(refundParams)
  getMyOrders()
  }catch{
    return
  }finally{
    styleCtrl.refundDialogVisible=false
  }
}
// 退款原因配置
const refundReasons = [
  { label: '不喜欢课程内容', value: 'dislike' },
  { label: '买错课程了', value: 'wrong_purchase' },
  { label: '课程质量不符合预期', value: 'quality_issue' },
  { label: '价格不合适', value: 'price_issue' },
  { label: '其他原因', value: 'other' }
];
//退款数据集合
const refundCtrl=reactive({
selectedReason:'',// 选中的退款原因
otherReasonText:''// 其他原因输入文本
})
// 选中退款原因时触发
const selectReason=(reasonValue:string)=>{
  refundCtrl.selectedReason=reasonValue
  if(reasonValue!=='other') refundCtrl.otherReasonText=''
  }
//取消订单
const cancelOrder=async(orderId:string)=>{
  try{
await ElMessageBox.confirm('是否取消订单？','温馨提示',{type:'warning'})
  await cancelOrderAPI(orderId)
  getMyOrders()
  }catch{return}
}
// 去支付
const toPay=async(orderId:string)=>{
  const paymentPageRes= await goPayAPI(orderId)
  const paymentPage=paymentPageRes.data.data //支付页面
 const newWindow= window.open('','_blank')
   if (newWindow) {
    // 将支付页面内容写入新窗口
    newWindow.document.writeln(paymentPage)
    newWindow.document.close()
  } else {
    ElMessage.error('无法打开新窗口，请检查浏览器设置')
  }
}
</script>
<template>
  <div class="order-management-page">
  <!-- 页面头部 -->
  <header class="page-header">
    <h1>订单管理</h1>
    <div class="header-actions">
      <button class="refresh-btn" @click="getMyOrders">刷新数据</button>
      <button class="batch-delete-btn" style="margin-left: 10px;" @click="batchDel">批量删除</button>
    </div>
  </header>
  <!-- 筛选区域 -->
  <div class="filter-panel">
    <div class="filter-group">
      <!-- 订单状态选择 -->
      <label>订单状态</label>
      <a-select
      v-model:value="formOption.condition.status"
      style="width: 120px"
      allowClear
      @change="getMyOrders"
    >
      <a-select-option :value="status.code" v-for="status in orderStatusList" :key="status.code">{{ status.name }}</a-select-option>
    </a-select>
    </div>
    <!-- 订单创建时间选择 -->
    <div class="filter-group">
      <label>时间范围</label>
      <input type="date" class="date-input" placeholder="开始日期" v-model="formOption.condition.startTime">
      <span class="date-separator">至</span>
      <input type="date" class="date-input" placeholder="结束日期" v-model="formOption.condition.endTime">
    </div>
    <!-- 订单搜索 -->
    <div class="filter-group">
      <label>搜索</label>
      <div class="search-box">
        <input type="text" placeholder="订单号" v-model="formOption.condition.orderNo">
          <i class="bi bi-x-circle clearIcon" @click="clearOrderNo"  v-if="formOption.condition.orderNo" ></i>
        <button class="search-btn" @click="getMyOrders">搜索</button>
      </div>
    </div>
    
    <button class="reset-filter-btn" @click="resetFilter">重置筛选</button>
  </div>
 <!-- 表格区域 -->
  <div class="table-container">
    <div class="table-wrapper">
      <table class="order-table">
        <thead>
          <tr>
            <th class="checkbox-col">
              <input type="checkbox" class="select-all"  v-model="checkAll">
            </th>
            <th>订单号</th>
            <th>课程名称</th>
            <th>价格</th>
            <th>支付方式</th>
            <th>订单状态</th>
            <th>创建时间</th>
            <th>支付时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in orderList" :key="order.id">
            <td>
              <input type="checkbox" class="select-item" v-model="order.isChecked">
            </td>
            <td>{{ order.orderNo }}</td>
            <td>{{ order.courseName }}</td>
            <td>¥{{ order.price.toFixed(2) }}</td>
            <td>{{ getPayTypeText(order.payWay) }}</td>
            <td>
              <span class="status-tag" :class="getStatusClass(order.status)">
                {{ orderStatusList.find(s => s.code === order.status)?.name }}
              </span>
            </td>
            <td>{{ order.createTime }}</td>
            <td>{{ order.payTime || '-' }}</td>
            <td class="operation-btns">
              <button class="pay-btn" v-if="order.status === 0" @click="toPay(order.id)">去支付</button>
              <button class="refund-btn" v-if="order.status === 1&& isWithinTwoHours(order.payTime)" @click="refund(order.id)">申请退款</button>
              <button class="delete-btn" @click="delOne(order.id)">删除</button>
              <button class="cancel-btn" v-if="order.status === 0" @click="cancelOrder(order.id)">取消订单</button>
            </td>
          </tr>
          <tr v-if="orderList.length === 0">
            <td colspan="9" class="empty-data">暂无订单数据</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
  <!-- 分页区域 -->
   <a-pagination
      v-model:current="formOption.page"
      v-model:pageSize="formOption.pageSize"
      show-quick-jumper
      :total="total"
      :show-total="(total:number) => `共 ${total} 条`"
      :show-size-changer="true"
      :pageSizeOptions="['5','10','20']"
      @change="getMyOrders"
        :locale="{
    items_per_page: '条/页',
    jump_to: '跳至',
    page: '页',
  }"
    />
    <!-- 退款原因dialog -->
  <el-dialog
  v-model="styleCtrl.refundDialogVisible"
  title="申请退款"
  width="500"
  >
    <div class="refund-container">
      <p class="refund-label">请选择退款原因：</p>
      
      <!-- 退款原因选项列表 -->
      <ul class="refund-reason-list">
        <li 
          v-for="(reason, index) in refundReasons" 
          :key="index"
          class="reason-item"
          :class="{ 'active': refundCtrl.selectedReason === reason.value }"
          @click="selectReason(reason.value)"
        >
          <span class="reason-text">{{ reason.label }}</span>
          <el-icon v-if="refundCtrl.selectedReason === reason.value" class="check-icon"><Check /></el-icon>
        </li>
      </ul>
      <!-- 其他原因输入框（动态显示） -->
      <div 
        class="other-reason-input" 
        v-if="refundCtrl.selectedReason === 'other'"
      >
        <el-input
          v-model="refundCtrl.otherReasonText"
          type="textarea"
          autosize
          placeholder="请输入具体退款原因"
          maxlength="100"
          show-word-limit
          :rows="3"
        ></el-input>
      </div>
    </div>
    
    <template #footer>
      <el-button @click="styleCtrl.refundDialogVisible = false">取消</el-button>
      <el-button 
        type="primary" 
        @click="submitRefund"
      >
        提交退款申请
      </el-button>
    </template>
  </el-dialog>
</div>

</template>
<style scoped lang="less">
/* 基础样式 */
.order-management-page {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
  box-sizing: border-box;
}
/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
   h1 {
  font-size: 20px;
  color: #1d2129;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
   button {
  padding: 6px 16px;
  border-radius: 4px;
  border: 1px solid #d9d9d9;
  background-color: #fff;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s;
  &:hover{
  background-color: #f5f5f5;
  border-color: #b3b3b3;
  }
}
.batch-delete-btn {
  color: #f53f3f;
  border-color: #f53f3f;
}
}
}
/* 筛选区域 */
.filter-panel {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  padding: 16px;
  background-color: #fff;
  border-radius: 4px;
  margin-bottom: 20px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  .filter-group {
  display: flex;
  align-items: center;
  gap: 8px;
  label {
  font-size: 14px;
  color: #4e5969;
  white-space: nowrap;
}
 input,
 select {
  padding: 6px 12px;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  font-size: 14px;
  min-width: 140px;
}
.search-box {
  position: relative;
  display: flex;
   input {
  border-right: none;
  border-radius: 4px 0 0 4px;
  min-width: 200px;
}
.clearIcon {
  position: absolute;
  right: 60px;
  top: 25%;
  cursor: pointer;
}

.search-btn {
  padding: 6px 12px;
  background-color: #1890ff;
  color: white;
  border: none;
  border-radius: 0 4px 4px 0;
  cursor: pointer;
  
  &:hover {
    background-color: #096dd9;
  }
}
}
}
.reset-filter-btn {
  margin-left: auto;
  padding: 6px 16px;
  background-color: transparent;
  color: #4e5969;
  border: 1px solid #d9d9d9;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
    &:hover{
  background-color: #f5f5f5;
  border-color: #b3b3b3;
  }
}
}

/* 表格区域 */
.table-container {
  background-color: #fff;
  border-radius: 4px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  margin-bottom: 20px;
  overflow: hidden; /* 隐藏溢出 */
}

.table-wrapper {
  max-height: 500px; /* 设置最大高度 */
  overflow-y: auto; /* 启用垂直滚动 */
}

.order-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.order-table thead th {
  background-color: #f7f8fa;
  position: sticky;
  top: 0;
  z-index: 10;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f2f5;
}

.order-table th,
.order-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f2f5;
  font-size: 14px;
}

.order-table th {
  background-color: #f7f8fa;
  color: #4e5969;
  font-weight: 500;
}

.checkbox-col {
  width: 50px;
}

.empty-data {
  text-align: center;
  padding: 40px;
  color: #999;
}

/* 状态标签样式 */
.status-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}
// 待支付
.status-pending {
  background-color: #fff7e6;
  color: #ff7d00;
}
// 已支付
.status-paid {
  background-color: #e8f3ff;
  color: #1890ff;
}
// 已取消
.status-cancelled {
  background-color: #f2f3f5;
  color: #86909c;
}
// 已退款
.status-refunded {
  background-color: #fff1f0;
  color: #f53f3f;
}
/* 操作按钮样式 */
.operation-btns {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
   button {
  padding: 4px 8px;
  border-radius: 4px;
  border: none;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}



.pay-btn {
  background-color: #e6f7ff;
  color: #1890ff;
}

.refund-btn {
  background-color: #fff7e6;
  color: #ff7d00;
}

.delete-btn {
  background-color: #fff1f0;
  color: #f53f3f;
}

.cancel-btn {
  background-color: #f2f3f5;
  color: #86909c;
}

 button:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}
}

.refund-container {
  padding: 10px 0;
}

.refund-label {
  font-size: 14px;
  color: #333;
  margin-bottom: 16px;
  font-weight: 500;
}

.refund-reason-list {
  list-style: none;
  padding: 0;
  margin: 0 0 20px 0;
}

.reason-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    border-color: #4096ff;
    background-color: #f0f7ff;
  }

  &.active {
    border-color: #4096ff;
    background-color: #f0f7ff;
  }
}

.reason-text {
  font-size: 14px;
  color: #333;
}

.check-icon {
  color: #4096ff;
  font-size: 16px;
}

.other-reason-input {
  margin-top: 10px;
  padding: 10px 0;
}

// 修复图标样式冲突
:deep(.el-icon-check) {
  color: #4096ff;
}

// 优化按钮样式
:deep(.el-dialog__footer) {
  padding: 15px 20px 20px;
}
</style>
