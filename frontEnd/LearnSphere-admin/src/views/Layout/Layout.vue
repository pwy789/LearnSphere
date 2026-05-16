<template>
  <div class="layout">
    <div class="layout-side">

  <el-menu
  router
  background-color="#F8F9FA"
    default-active="/category"
    class="el-menu-vertical-demo"
 
 >
      <el-menu-item index="/statistics" >
<el-icon><Histogram /></el-icon>
      <template #title>
        <span>数据统计</span>
      </template>
    </el-menu-item>
    <el-menu-item index="/category">
    <el-icon><icon-menu /></el-icon>
      <template #title>
        <span>课程分类</span>
      </template>
    </el-menu-item>
    <el-sub-menu index="/view">
      <template #title>
      <el-icon>
      <View />
      </el-icon>
      <span>审核</span>
      </template>
  <el-menu-item index="/courseReview">
    <template #title>
      <el-icon><Reading /></el-icon>
      课程审核
    </template>
  </el-menu-item>
  <el-menu-item index="/examReview">
    <template #title>
    <el-icon><List /></el-icon>
      考试审核
    </template>
  </el-menu-item>    
    </el-sub-menu>
     <el-menu-item index="/courseManage">
     <el-icon><Management /></el-icon>
      <template #title>课程管理</template>
    </el-menu-item>
    <el-sub-menu index="/user">
      <template #title>
        <el-icon><UserFilled /></el-icon>
         <span>用户管理</span>
      </template>
    <el-menu-item index="/staff">
      <el-icon><User /></el-icon>
      <template #title>员工管理</template>
    </el-menu-item>
    <el-menu-item index="/student">
          <el-icon><User /></el-icon>
      <template #title>学员管理</template>
    </el-menu-item>
    </el-sub-menu>
     <el-menu-item index="/orderManage">
   <el-icon><Tickets /></el-icon>
      <template #title>订单管理</template>
    </el-menu-item>
    <el-menu-item index="/vectorStore">
   <el-icon><DataBoard /></el-icon>
      <template #title>向量数据库</template>
    </el-menu-item>
  </el-menu>
    </div>
    <div class="layout-router">
      <!-- header区域 -->
       <header>
         <div class="header-content">
           <div class="user-info">
             <el-dropdown>
               <span class="el-dropdown-link">
                 管理员
                 <el-icon><arrow-down /></el-icon>
               </span>
               <template #dropdown>
                 <el-dropdown-menu>
                   <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
                 </el-dropdown-menu>
               </template>
             </el-dropdown>
           </div>
         </div>
       </header>
  <router-view/>
    </div>

  </div>

</template>

<script setup lang="ts">
 
import {
  User,
  Menu as IconMenu,
  View,
  DataBoard,
  Management,
  Reading,
  List,
  Histogram,
  UserFilled,
  Tickets,
  ArrowDown
} from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/User'
import { message } from 'ant-design-vue'

const router = useRouter()
const userStore = useUserStore()

const logout = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    // 清除用户令牌
    userStore.clearTokens()
    
    // 提示用户登出成功
    message.success('已成功退出登录')
    
    // 跳转到登录页
    router.push('/login')
  } catch  {
   
  }
}
 
</script>

<style scoped lang="less">
 
.layout{
  display: flex;
  height: 100vh;
  overflow: hidden;
  .layout-side {
    transition: width 0.3s ease;
  }
  :deep(.el-menu:not(.el-menu--collapse)) {
    width: 190px;
  }
  
  .layout-router{
    flex:1;
    header{
      background-color: #FFFFFF;
      height: 60px;
      box-shadow: 2px 2px 3px rgba(0,0,0,0.2);
      margin-bottom: 10px;
      
      .header-content {
        display: flex;
        justify-content: flex-end;
        align-items: center;
        height: 100%;
        padding-right: 20px;
      }
      
      .user-info {
        .el-dropdown-link {
          cursor: pointer;
          color: #606266;
          
          &:hover {
            color: #409EFF;
          }
        }
      }
    }
    flex: 1;
  }
}
</style>