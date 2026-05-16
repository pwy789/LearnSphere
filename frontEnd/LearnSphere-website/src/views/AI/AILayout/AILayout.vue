<script setup lang="ts">
import { Clock } from '@element-plus/icons-vue'
import { ref, onMounted, reactive } from 'vue';
import LoginRegistry from '@/components/LoginRegistry.vue';
import { useAIStore } from '@/stores/AI';
import { useUserStore } from '@/stores/User';
import router from '@/router';
import CustomOptions from '../components/CustomOptions.vue';
import { batchDeleteChatAPI, getChatListAPI, renameChatNameAPI } from '@/apis/AI';
import { ElMessageBox } from 'element-plus';
import { useRoute } from 'vue-router';
const route = useRoute()
const customOptionsRefs = ref<InstanceType<typeof CustomOptions>[]>([]) //历史对话选项栏refs
const loginRegistryRef = ref<InstanceType<typeof LoginRegistry> | null>(null); //登录注册dialog组件ref
const loginOptionsRef = ref<InstanceType<typeof CustomOptions>>() //登录选项栏ref
const AIStore = useAIStore()
const userStore = useUserStore()
const pageParams = reactive({
  page: 1,
  pageSize: 20,
})
//获取会话列表集合
const getChatList = async () => {
  const chatHistoryListRes = await getChatListAPI(pageParams)
  AIStore.setChatHistoryList(chatHistoryListRes.data.data)
}
onMounted(async () => {
  const sessionId = route.params.id as string
  if (sessionId) AIStore.sessionIdActive = sessionId

  window.addEventListener('keydown', handleCtrlK)
  //获取对话列表集合
  if (userStore.doubleToken) getChatList()
})
//监听ctrl+k事件
const handleCtrlK = (e: KeyboardEvent) => {
  if (e.ctrlKey && e.key === 'k') {
    e.preventDefault()
    newChat()
  }
}
//打开登录选项栏
const openLoginOptions = () => {
  if (!loginOptionsRef.value) return
  loginOptionsRef.value.showCustomOptions()
}
//回到首页
const toHome = () => {
  ElMessageBox.confirm('是否回到首页？', '回到首页', { type: 'warning' }).then(() => {
    loginOptionsRef.value?.hideCustomOptions()
    router.push('/')
  }).catch(() => { })
}
//退出登录
const logout = () => {
  ElMessageBox.confirm('是否退出登录？', '退出登录', { type: 'warning' }).then(() => {
    userStore.removeUserInfo()
    localStorage.removeItem('student')
    router.replace('/')
  }).catch(() => { })
}
// 选中某一个会话时触发
const handleChooseSession = (sessionId: string) => {
  console.log(1);

  AIStore.sessionIdActive = sessionId
  router.push(`/ai/chat/${sessionId}`)
}
const toLogin = () => {
  if (loginRegistryRef.value) {
    loginRegistryRef.value.openDialog()
  }
}
const newChat = () => {
  router.push('/ai/chat/new')
}

let nextPageTimer: number
// 滚动到底部时获取下一页历史对话
const handleScrollToLower = (e: Event) => {
  if (pageParams.page * pageParams.pageSize >= AIStore.chatHistoryList!.total) return

  const target = e.target as HTMLElement;
  const { scrollTop, scrollHeight, clientHeight } = target;
  // 精确判断是否滚动到底部
  if (Math.abs(scrollHeight - scrollTop - clientHeight) < 1) {
    if (nextPageTimer) clearTimeout(nextPageTimer)
    nextPageTimer = setTimeout(async () => {
      pageParams.page++
      const chatHistoryListRes = await getChatListAPI(pageParams)
      AIStore.pushChatHistoryList(chatHistoryListRes.data.data)
    }, 1000);
  }
}
// 显示选项栏
const showOptions = (sessionId: string, index: number) => {
  customOptionsRefs.value[index].showCustomOptions()
  //关闭其他的选项栏
  for (let i = 0; i < customOptionsRefs.value.length; i++) {
    if (i !== index) {
      customOptionsRefs.value[i].hideCustomOptions()
    }
  }
}
// 删除会话
const delChat = async (sessionId: string, index: number) => {
  try {
    await ElMessageBox.confirm('会话删除后，聊天记录不可再见', '是否删除该会话？', { type: 'warning' })
    //执行删除会话
    await batchDeleteChatAPI([sessionId])
    //获取会话列表
    await getChatList()
    router.replace('/ai/chat')
  } catch {
    return
  } finally {
    customOptionsRefs.value[index].hideCustomOptions()
  }
}
// 重命名会话
const renameChat = async (sessionId: string, index: number) => {
  try {
    const renameRes: { value: string } = await ElMessageBox.prompt('请输入新的会话名称', '重命名会话', { inputValue: AIStore.chatHistoryList?.data.find(item => item.sessionId === sessionId)?.title })
    const newName = renameRes.value
    await renameChatNameAPI(sessionId, newName)
    await getChatList()
  } catch { return }
  finally {
    customOptionsRefs.value[index].hideCustomOptions()
  }
} 
</script>
<template>
  <div class="ai-layout">
    <!--侧边栏 -->
    <div class="menu">
      <!-- logo和ai名称和新对话区域 -->
      <div class="logo-name-newSession">
        <!-- 左侧logo以及ai名称 -->
        <div class="left">
          <img src="@/assets/ai-logo.jpg" class="logo">
          <span class="name">豆霸</span>
        </div>
        <!-- 新对话 -->
        <li class="newSession" @click="newChat">
          <div class="left">
            <i class="bi bi-plus-lg plusIcon"></i>
            <span>新对话</span>
          </div>
          <div class="right">
            <div class="key">ctrl</div>
            <div class="key">k</div>
          </div>
        </li>
      </div>
      <!-- 可滚动区域 -->
      <div class="enable-scroll" @scroll="handleScrollToLower">
        <!-- 选项栏 -->
        <ul class="menu-list">
          <!-- 图像生成 -->
          <li class="menu-item" @click="router.push('/ai/chat/create-image')">
            <i class="bi bi-card-image menuItemIcon"></i>
            <span>图像生成</span>
          </li>
        </ul>
        <!--历史对话  -->
        <dl class="history-session">
          <dt>
            <span class="title">历史对话</span>
            <div class="iconBox">
              <el-icon color="#AAAAAC" size="16" @click="router.push('/ai/chat/thread/list')">
                <Clock />
              </el-icon>
            </div>
          </dt>
          <dd class="session-item" v-for="(chat, index) in AIStore.chatHistoryList?.data" :key="chat.sessionId"
            @click="handleChooseSession(chat.sessionId)"
            :class="{ 'action-session': AIStore.sessionIdActive === chat.sessionId }">
            <div class="left">
              <div class="iconBox">
                <i class="bi bi-chat-left-dots messageIcon"></i>
              </div>
              <!-- 会话标题 -->
              <p class="title" :class="{ 'action-title': AIStore.sessionIdActive === chat.sessionId }">{{ chat.title }}
              </p>
            </div>
            <!-- 会话设置 -->
            <div class="setting">
              <span @click.stop="showOptions(chat.sessionId, index)" class="dots">...</span>
              <!-- 自定义选项栏 -->
              <CustomOptions ref="customOptionsRefs" class="my-options">
                <li @click.stop="renameChat(chat.sessionId, index)"><i class="bi bi-pen optionIcon"></i><span>重命名</span>
                </li>
                <li class="remove-option" @click.stop="delChat(chat.sessionId, index)"><i
                    class="bi bi-trash optionIcon"></i><span>删除</span></li>
              </CustomOptions>
            </div>
          </dd>
        </dl>
      </div>
    </div>
    <!-- 内容区域 -->
    <div class="content">
      <!-- 已登录 -->
      <div class="already-login" v-if="userStore.personInfo" @click.stop="openLoginOptions">
        <!-- 用户头像 -->
        <div class="avatarContent">
          <img src="@/assets/avatar.png" class="notAvatar" v-if="!userStore.personInfo.avatar">
          <img :src="userStore.personInfo.avatar" v-else class="haveAvatar">
        </div>
        <!-- 选项栏 -->
        <customOptions ref="loginOptionsRef" class="loginOptions">
          <li @click="toHome"><i class="bi bi-house loginOptionsIcon"></i><span>回到首页</span></li>
          <li @click="logout"><i class="bi bi-door-open loginOptionsIcon"></i> <span>退出登录</span></li>
        </customOptions>
      </div>
      <!-- 未登录 -->
      <div class="not-login" v-else @click="toLogin">
        <div>
          <span>登录</span>
        </div>
      </div>
      <routerView :key="route.fullPath"></routerView>
    </div>
    <!-- 登录注册组件 -->
    <LoginRegistry ref="loginRegistryRef"></LoginRegistry>
  </div>
</template>
<style scoped lang="less">
.ai-layout {
  display: flex;
  height: 100%;

  .menu {
    width: 280px;
    background-color: #F3F4F6;
    padding: 0 10px 0;
    display: flex;
    flex-direction: column;
  }

  .content {
    flex: 1;
    overflow: hidden;

    .already-login {
      position: absolute;
      right: 10px;
      top: 10px;
      z-index: 1;
      cursor: pointer;

      .avatarContent {
        width: 40px;
        height: 40px;
        background-color: #E1F0FF;
        border-radius: 50%;
        display: flex;
        justify-content: center;
        align-items: center;
        overflow: hidden;

        .notAvatar {
          width: 70%;
          height: 70%;
        }

        .haveAvatar {
          width: 100%;
          height: 100%;
        }
      }

      .loginOptions {
        position: absolute;
        right: 20px;

        .loginOptionsIcon {
          font-size: 18px;
          margin-right: 10px;
        }
      }
    }

    .not-login {
      background-color: #232629;
      width: 75px;
      height: 36px;
      border-radius: 15px;
      position: absolute;
      right: 10px;
      top: 10px;
      color: #FFFFFF;
      text-align: center;
      line-height: 36px;
      user-select: none;
      cursor: pointer;
      z-index: 1;
    }

  }
}

// logo名称区域
.logo-name-newSession {
  margin-bottom: 10px;
  height: 100px;

  .left {
    .logo {
      width: 40px;
      height: 40px;
      border-radius: 50%;
    }

    .name {
      user-select: none;
      display: inline-block;
      font-weight: bold;
      font-size: 15px;
      color: rgba(0, 0, 0, 0.85);
      margin: 15px 0 0 5px;
    }
  }

  .newSession {
    cursor: pointer;
    display: flex;
    align-items: center;
    height: 42px;
    border-radius: 12px;
    padding: 0 5px;
    margin-bottom: 8px;
    margin-top: 6px;
    justify-content: space-between;
    background-color: #E5EBF7;
    border: 1px solid #C2D6F8;

    &:hover {
      background-color: #DAE4F7;
    }

    .left {
      display: flex;
      align-items: center;
      color: #0057FF;
      font-weight: bold;
    }

    .right {
      display: flex;
      align-items: center;
      gap: 2px;

      .key {
        height: 12px;
        padding: 0 3px;
        border: 1px solid #ADC7F9;
        color: #ADC7F9;
        line-height: 12px;
        font-size: 12px;
        text-align: center;
      }
    }

    .plusIcon {
      font-size: 18px;
      margin: 0 8px 0 3px;
    }
  }
}

// 可滚动区域
.enable-scroll {
  flex: 1;
  overflow: scroll;

  // 自定义滚动条样式
  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background-color: #CFD0D1;
    border-radius: 3px;
  }

  &::-webkit-scrollbar-thumb:hover {
    background-color: #B0B1B2;
  }
}

// 选项栏区域
.menu-list {
  padding-bottom: 8px;
  border-bottom: 1px solid #D5D6D8;

  .menuItemIcon {
    font-size: 18px;
    margin: 0 8px 0 3px;
  }

  .menu-item {
    display: flex;
    align-items: center;
    height: 42px;
    border-radius: 12px;
    padding: 0 5px;
    margin-bottom: 8px;
    cursor: pointer;
    color: #242425;

    &:hover {
      background-color: #E9EAEC;
    }
  }

}

// 历史对话
.history-session {

  dt {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 40px;
    padding-top: 10px;

    .iconBox {
      width: 22px;
      height: 22px;
      text-align: center;
      line-height: 29px;
      border-radius: 6px;
      cursor: pointer;

      &:hover {
        background-color: #E9EAEC;
      }
    }

    .title {
      margin-left: 10px;
      color: #AAAAAC;
      font-size: 12px;
      font-weight: bold;
      max-width: 80px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap; // 添加这行确保文本在一行内显示
    }
  }

  .session-item {
    position: relative;
    height: 42px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    cursor: pointer;

    &:hover {
      background-color: #E9EAEC;
    }

    &.action-session {
      background-color: #FFFFFF;
    }

    .left {
      display: flex;

      .iconBox {
        margin: 0 10px;
        height: 20px;
        width: 20px;
        line-height: 20px;
        text-align: center;
        border-radius: 50%;
        background-color: #F9FAFB;

        .messageIcon {
          font-size: 10px;
        }
      }
    }

    .title {
      max-width: 180px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap; // 添加这行确保文本在一行内显示
      color: #242425;

      &.action-title {
        font-weight: bold;
        color: #262626;
      }
    }

    .setting {
      position: absolute;
      right: 10px;
      top: 12%;
      font-size: 18px;
      color: #BBBBBB;

      .dots {
        user-select: none;
      }

      .my-options {
        position: absolute;
        right: 0;
        bottom: 100%;
        font-size: 14px;
        color: #262626;

        .remove-option {
          color: #FE493F;
        }

        .optionIcon {
          margin-right: 10px;
        }
      }
    }
  }
}
</style>