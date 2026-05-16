<template>
  <div class="list">
    <!-- 顶部面板 -->
    <div class="panel my-container">
      <!-- 标题 -->
      <strong class="title">历史对话</strong>
      <!-- 操作 -->
      <div class="operate">
        <div class="more">
<span @click.stop="customOptionsRef?.showCustomOptions()">...</span>
        </div>
        
         <CustomOptions ref="customOptionsRef" class="my-options">
          <li class="del-option" @click="delBatch"><i class="bi bi-trash trashIcon"></i>批量删除对话</li>
         </CustomOptions>
      </div>
    </div>
    <!-- 内容区域 -->
    <div class="content" v-if="chatList.length">
      <!-- 列表项 -->
      <ul 
        class="chatList my-container" 
        @scroll="handleScrollToLower"
        :style="{ height: chatListMaxHeight }"
      >
        <li class="chat-item" v-for="chat in chatList" :key="chat.sessionId" @click="handleChooseSession(chat.sessionId)">
          <!-- 左侧多选按钮 -->
          <a-checkbox v-if="showOperate&&chatActiveList.length" 
          :checked="chatActiveList.find(c=>c.sessionId===chat.sessionId)!.isActive"
          @change="(e:Event)=>handleChooseChange(e,chat.sessionId)"
          ></a-checkbox>
          <!-- 右侧对话信息 -->
          <div class="info">
            <div class="top">
              <i class="bi bi-chat-left-dots message-icon"></i>
              <b class="title">{{chat.title}}</b>
            </div>
            <p class="bottom" v-html="chat.content"></p>
          </div>
        </li>
      </ul>
      <!-- 底部操作栏 -->
      <div 
        class="operate my-container" 
        v-if="showOperate"
      >
        <div class="left">
          <!-- 多选框 -->
          <a-checkbox :checked="checkedAll" @change="handleCheckAll"></a-checkbox>
          <span>已选 {{activeChats}} 个对话</span>
        </div>
        <div class="right">
          <button class="operate-btn cancel-btn" @click="showOperate = false">取消</button>
          <button :disabled="!activeChats" :class="{'rm-disabled':!activeChats}" class="operate-btn remove-btn" @click="rmOpen=true">删除</button>
        </div>
      </div>
    </div>
    <!-- 空 -->
     <a-empty description="暂无数据" :image="aiLogo" v-else/>
    <!-- 确认删除Dialog -->
      <a-modal v-model:open="rmOpen" title="确定删除会话？" cancelText="取消" okText="删除" :okButtonProps="{danger:true}" @ok="remove">
      <p>删除后，聊天记录将不可恢复。</p>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, computed,onMounted, reactive } from 'vue';
import {batchDeleteChatAPI, getChatDetailListAPI, getChatListAPI} from '@/apis/AI';
import type { ChatHistoryDetail } from '@/types/AI';
import CustomOptions from '../components/CustomOptions.vue';
import router from '@/router';
import aiLogo from '@/assets/ai-logo.jpg';
import { useAIStore } from '@/stores/AI';
const AIStore=useAIStore()
const  rmOpen=ref(false) //删除dialog控制器
const customOptionsRef=ref<InstanceType<typeof CustomOptions>>()
//分页参数
const pageParams=reactive({
  page:1,
  pageSize:15,
  total:0
})
//对话数据
const chatList=ref<ChatHistoryDetail[]>([])
//获取历史对话
const getChatList=async()=>{
  const pageRes= await getChatDetailListAPI({page:pageParams.page,pageSize:pageParams.pageSize})
  pageParams.total=pageRes.data.data.total
  if(pageParams.page===1){
    chatList.value=[]
    chatActiveList.value=[]
  chatList.value=pageRes.data.data.data
    chatList.value.forEach(chat=>{
    chatActiveList.value.push({
      sessionId:chat.sessionId,
      isActive:false
    })
  })
  }else{
    chatList.value.push(...pageRes.data.data.data)
    pageRes.data.data.data.forEach(chat=>{
      chatActiveList.value.push({
        sessionId:chat.sessionId,
        isActive:false
      })

    })
  }


}
// 已选中的对话历史
const chatActiveList=ref<{sessionId:string,isActive:boolean}[]>([])
onMounted(async()=>{
  await getChatList()
})
// 控制操作栏显示状态
const showOperate = ref(false);
let nextPageTimer:number|null;
// 滚动到底部时获取下一页数据
const handleScrollToLower = (e: Event) => {
  if(pageParams.page*pageParams.pageSize>=pageParams.total) return 
  const target = e.target as HTMLElement;
  const { scrollTop, scrollHeight, clientHeight } = target;
  if (Math.abs(scrollHeight - scrollTop - clientHeight) < 1) {
    if(!nextPageTimer){
     nextPageTimer= setTimeout(() => {
       pageParams.page++
       getChatList()
       nextPageTimer=null
     }, 1000);
  }
  }
};
// 动态计算chatList的最大高度
const chatListMaxHeight = computed(() => {
  // 基础高度：视口高度减去顶部面板高度
  const baseHeight = 'calc(100vh - 160px)';
  // 如果显示操作栏，则减去操作栏高度，否则不减去
  return showOperate.value 
    ? `calc(${baseHeight} - 64px)` 
    : baseHeight;
});
// 动态计算当前选中的项
const activeChats = computed(() => {
  return chatActiveList.value.filter(chat => chat.isActive).length;
});
//动态计算全选按钮的选中状态
const checkedAll = computed(() => {
  return chatActiveList.value.every(chat => chat.isActive);
});
// 选中某一个会话
const handleChooseSession=(sessionId:string)=>{
  if(!showOperate.value){
    //操作栏没有显示，则是跳转至会话详情
    AIStore.setSessionIdActive(sessionId)
    return router.push(`/ai/chat/${sessionId}`)
  }
  //操作栏显示，则切换选中状态
  chatActiveList.value.find(chat=>chat.sessionId===sessionId)!.isActive=!chatActiveList.value.find(chat=>chat.sessionId===sessionId)!.isActive
}
// 处理全选
const handleCheckAll=(e:any)=>{
    chatActiveList.value.forEach(chat=>{
      chat.isActive=e.target.checked
    })
}
// 处理选项变动
const handleChooseChange=(e:any,sessionId:string)=>{
    chatActiveList.value.find(item=>item.sessionId===sessionId)!.isActive=e.target.checked
}
// 批量删除选项栏点击时触发
const delBatch=()=>{
  showOperate.value=true
  if(customOptionsRef.value) customOptionsRef.value.hideCustomOptions()  
}
// 确认删除
const remove=async()=>{
 const removeSessionIds= chatActiveList.value.filter(chat=>chat.isActive).map(chat=>chat.sessionId)
 try{
  await batchDeleteChatAPI(removeSessionIds)
  //重新获取数据
  pageParams.page=1
 getChatList()
 //重新加载layout页面的会话列表
 const chatListRes= await getChatListAPI({page:1,pageSize:10})
   AIStore.setChatHistoryList(chatListRes.data.data)
 }catch{return}
 finally{
  rmOpen.value=false
 }
}
</script>

<style scoped lang="less">
.list {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.my-container {
  padding: 0 250px;
}
// 顶部面板
.panel {
  display: flex;
  justify-content: space-between;
  align-items: end;
  padding-bottom: 20px;
  border-bottom: 1px solid #EBEBEB;
  height: 160px;

  .title {
    font-size: 20px;
  }
  .operate{
    position: relative;
  .more {
    user-select: none;
    cursor: pointer;
    width: 20px;
    height: 20px;
    line-height: 8px;
    border-radius: 6px;
    text-align: center;
    &:hover {
      background-color: #F5F5F5;
    }

    span {
      font-size: 20px;
    }
  }
  .my-options{
    position: absolute;
    right: -100%;
    top: 80%;
  }
  }

}
// 内容区域
.content {
  flex: 1;
  display: flex;
  flex-direction: column;

  .chatList {
    overflow: auto;
    // 移除固定高度设置，由JS动态计算
    &::-webkit-scrollbar {
      display: none;
    }
    .chat-item {
      cursor: pointer;
      height: 106px;
      padding: 15px 0;
      display: flex;
      border-bottom: 1px solid #F5F5F5; // 增加分隔线，视觉更清晰
      .ant-checkbox-wrapper {
        margin-bottom: 60px;
      }

      .info {
        margin-left: 25px;
        flex: 1; // 让信息区域占满剩余空间

        .top {
          .message-icon {
            font-size: 11px;
          }

          .title {
            margin-left: 15px;
            font-size: 16px;
            line-height: 12px;
            cursor: pointer;
            user-select: none;

            &:hover {
              color: #186DFF;
            }
          }
        }

        .bottom {
          user-select: none;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          line-clamp: 2;
          -webkit-box-orient: vertical;
          overflow: hidden;
          text-overflow: ellipsis;
          font-size: 14px;
          color: #666666;
          line-height: 1.5;
          margin: 10px 0 0 0;
          color: #666;
        }
      }
    }
  }

  .operate {
    border-top: 1px solid #E0E0E0;
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    transition: all 0.3s ease; // 增加过渡效果，显示隐藏更平滑

    .left {
      span {
        margin-left: 20px;
        user-select: none;
        cursor: pointer;
      }
    }

    .right {
      .operate-btn {
        height: 36px;
        width: 93px;
        border: none;
        border-radius: 8px;
        border: 1px solid #EDEDED;
        margin: 0 6px;
        cursor: pointer; // 增加鼠标指针效果

        &.cancel-btn {
          background-color: #FFFFFF;

          &:hover {
            background-color: #F5F5F5;
          }
        }

        &.remove-btn {
          color: #FFFFFF;
          background-color: #FF3B30;

          &:hover {
            background-color: #CC2F26;
          }
          &.rm-disabled{
            cursor: not-allowed;
            opacity: 0.1;
          }
        }
      }
    }
  }
}
// 自定义选项栏
.custom-options{
  .del-option{
    color: #FF3B30;
    .trashIcon{
      font-size: 16px;
      margin-right:8px;
    }
  }
}
</style>