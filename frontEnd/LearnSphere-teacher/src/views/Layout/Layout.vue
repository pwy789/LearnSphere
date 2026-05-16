<script setup lang="ts">
import { onMounted } from 'vue';
import { getPersonInfoAPI } from '@/apis/Teacher'
import { useTeacherStore } from '@/stores/teacher';
import { VideoCamera, Setting, DocumentAdd, Document, Memo, Management, TrophyBase, Postcard } from '@element-plus/icons-vue'
import { Modal } from 'ant-design-vue';
import router from '@/router';


const teacherStore = useTeacherStore()
//获取用户基本信息
onMounted(async () => {
  try {
    const res = await getPersonInfoAPI()
    teacherStore.setUserInfo(res.data.data)
  } catch {
    return
  }
})
const handleCommand = (command: string) => {
  switch (command) {
    case 'logout':
      Modal.confirm({
        title: '退出登录',
        content: '您确认要退出登录吗',
        okText: '确认',
        cancelText: '取消',
        onOk() {
          teacherStore.clearToken()
          router.replace('/login')
        }
      })
      break;
  }
}
</script>
<template>
  <el-container class="layout-container-demo">
    <el-aside width="200px">
      <el-scrollbar>
        <div class="user">
          <img :src="teacherStore.userInfo?.avatar" alt="用户头像" class="avatar">
          <p class="name">{{ teacherStore.userInfo?.name }}</p>
        </div>
        <el-menu router>
          <el-menu-item index="/myResource">
            <template #title>
              <el-icon>
                <VideoCamera />
              </el-icon>
              <span>我的资源库</span>
            </template>
          </el-menu-item>
          <el-menu-item index="/create">
            <template #title>
              <el-icon>
                <DocumentAdd />
              </el-icon>
              <span>新建课程</span>
            </template>
          </el-menu-item>
          <el-menu-item index="/draft">
            <template #title>
              <el-icon>
                <Memo />
              </el-icon>
              <span>草稿箱</span>
            </template>
          </el-menu-item>
          <el-menu-item index="/manage">
            <template #title>
              <el-icon>
                <Management />
              </el-icon>
              <span>课程管理</span>
            </template>
          </el-menu-item>
          <el-sub-menu index="/exam">
            <template #title>
              <el-icon>
                <TrophyBase />
              </el-icon>
              <span>考试</span>
            </template>

            <el-menu-item index="/exam/QuestionBank">
              <template #title>
                <el-icon>
                  <Document />
                </el-icon>
                <span>题库</span>
              </template>
            </el-menu-item>
            <el-menu-item index="/exam">
              <template #title>
                <el-icon>
                  <Postcard />
                </el-icon>
                <span>考卷</span>
              </template>
            </el-menu-item>
          </el-sub-menu>

        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container>
      <el-header style="text-align: right; font-size: 12px">
        <div class="toolbar">
          <el-dropdown @command="handleCommand">
            <el-icon style="margin-right: 8px; margin-top: 1px">
              <setting />
            </el-icon>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <span>{{ teacherStore.userInfo?.name }}</span>
        </div>
      </el-header>

      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>



<style scoped lang="less">
.layout-container-demo {
  height: 100vh;
}

.layout-container-demo .el-header {
  position: relative;
  background-color: #333;
  color: var(--el-text-color-primary);

}

.layout-container-demo .el-aside {
  color: var(--el-text-color-primary);
  background-color: #333;
}

.layout-container-demo .el-menu {
  border-right: none;
}

.layout-container-demo .el-main {
  padding: 0;
  overflow: hidden;
}

.layout-container-demo .toolbar {
  color: #ffffff;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  right: 20px;
}

.user {
  background-color: #f5f5f5;
  padding: 20px;

  .avatar {
    display: block;
    width: 80px;
    height: 80px;
    border-radius: 50%;
    margin: 0 auto;
  }

  .name {
    text-align: center;
    margin-top: 10px;
    font-size: 16px;

  }
}
</style>